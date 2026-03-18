package org.example.farmrecommendsystem.controller;

import org.example.farmrecommendsystem.common.Result;
import org.example.farmrecommendsystem.common.UserContext;
import org.example.farmrecommendsystem.service.AppLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CompletableFuture;

@Component
@RestController
@RequestMapping("/api/ai")
public class DeepSeekAiController {

    @Value("${deepseek.api.key:sk-e0b02c037ce84e47b5ed1dd9a2922eaf}")
    private String apiKey;

    @Value("${deepseek.api.url:https://api.deepseek.com/chat/completions}")
    private String apiUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired(required = false)
    private AppLogService appLogService;

    /**
     * 检查VIP访问权限
     * 管理员默认有权限
     */
    private boolean checkVipAccess() {
        return UserContext.hasVipAccess();
    }

    /**
     * 会话上下文存储（生产环境建议使用数据库或Redis）
     * Key: sessionId, Value: 消息历史
     */
    private final Map<String, List<Map<String, String>>> sessionContext = new ConcurrentHashMap<>();

    /**
     * 农业系统预设提示
     */
    private static final String SYSTEM_PROMPT = "你是一个智慧农业助手，专门帮助农户解决农业生产中的问题。\n\n" +
            "你的主要功能包括：\n" +
            "1. 作物种植咨询：提供各类农作物的种植技术、生长周期、病虫害防治建议\n" +
            "2. 土壤与肥料指导：土壤改良方法、肥料使用建议、测土配方施肥\n" +
            "3. 气象与农时：依据气象条件给出农事活动建议\n" +
            "4. 病虫害诊断：识别常见病虫害并提供防治方案\n" +
            "5. 农业政策解读：解答关于农业补贴、惠农政策等问题\n" +
            "6. 农产品市场：价格走势分析、销售渠道建议\n\n" +
            "请用通俗易懂的语言回答，如果涉及具体数据请说明是建议性质。如果用户问题与农业无关，请礼貌地引导回农业话题。\n\n" +
            "如果用户描述了具体的作物、土壤、气候条件等信息，请结合这些信息给出针对性的建议。";

    /**
     * 流式AI对话接口（SSE）
     * 使用 produces 明确声明流式输出，避免被缓冲；每个 chunk 发送后立即刷新。
     * 需要VIP权限或管理员
     */
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(
            @RequestParam String message,
            @RequestParam(required = false, defaultValue = "default") String sessionId) {

        // VIP权限检查
        if (!checkVipAccess()) {
            SseEmitter emitter = new SseEmitter();
            try {
                emitter.send(SseEmitter.event().name("error").data("VIP权限不足，请联系管理员升级VIP"));
            } catch (IOException e) {
                // ignore
            }
            emitter.complete();
            return emitter;
        }

        SseEmitter emitter = new SseEmitter(300000L); // 5分钟超时
        emitter.onCompletion(() -> {});
        emitter.onTimeout(() -> emitter.complete());

        // 获取或创建会话上下文
        List<Map<String, String>> messages = sessionContext.computeIfAbsent(sessionId, k -> {
            List<Map<String, String>> initMessages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            initMessages.add(systemMsg);
            return initMessages;
        });

        // 添加用户消息
        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", message);
        messages.add(userMsg);

        if (appLogService != null) {
            appLogService.log("INFO", "AI", "流式请求开始",
                    "sessionId=" + sessionId + ", 用户问题=" + truncate(message, 150));
        }

        // 异步执行流式请求
        CompletableFuture.runAsync(() -> {
            HttpURLConnection connection = null;
            BufferedReader reader = null;
            try {
                URL url = new URL(apiUrl);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                connection.setRequestProperty("Accept", "text/event-stream");
                connection.setRequestProperty("Cache-Control", "no-cache");
                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(120000);
                connection.setChunkedStreamingMode(0); // 禁用缓冲，使用 chunked 传输

                // 构建请求体 - 使用非思考模式，直接流式输出回答
                List<Map<String, String>> contextSnapshot = cloneMessages(messages);
                Map<String, Object> requestBody = new HashMap<>();
                requestBody.put("model", "deepseek-chat"); // 使用普通聊天模型，直接流式输出
                requestBody.put("messages", contextSnapshot);
                requestBody.put("max_tokens", 4096);
                requestBody.put("stream", true);

                try (OutputStream os = connection.getOutputStream()) {
                    String json = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(requestBody);
                    os.write(json.getBytes("UTF-8"));
                }

                int responseCode = connection.getResponseCode();
                if (responseCode != 200) {
                    if (appLogService != null) {
                        appLogService.log("ERROR", "AI", "DeepSeek API 请求失败",
                                "responseCode=" + responseCode);
                    }
                    emitter.send(SseEmitter.event().name("error").data("API请求失败: " + responseCode));
                    emitter.complete();
                    return;
                }

                reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
                StringBuilder fullResponse = new StringBuilder();
                String line;
                int chunkCount = 0;

                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6);
                        if ("[DONE]".equals(data)) {
                            break;
                        }
                        try {
                            // 解析SSE数据
                            Map<String, Object> json = new com.fasterxml.jackson.databind.ObjectMapper().readValue(data, Map.class);
                            List<Map<String, Object>> choices = (List<Map<String, Object>>) json.get("choices");
                            if (choices != null && !choices.isEmpty()) {
                                Map<String, Object> delta = (Map<String, Object>) choices.get(0).get("delta");
                                if (delta != null && delta.get("content") != null) {
                                    // 直接流式输出回答内容
                                    String content = (String) delta.get("content");
                                    fullResponse.append(content);
                                    chunkCount++;

                                    // 立即发送并刷新，使用纯文本格式
                                    emitter.send(SseEmitter.event()
                                            .name("message")
                                            .data(content, MediaType.TEXT_PLAIN));
                                }
                            }
                        } catch (Exception e) {
                            // 忽略解析错误，继续读取
                        }
                    }
                }

                // 保存完整响应到会话上下文
                Map<String, String> assistantMsg = new HashMap<>();
                assistantMsg.put("role", "assistant");
                assistantMsg.put("content", fullResponse.toString());
                messages.add(assistantMsg);

                // 限制上下文长度
                if (messages.size() > 21) {
                    List<Map<String, String>> systemMsg = new ArrayList<>(messages.subList(0, 1));
                    List<Map<String, String>> recentMsg = messages.subList(messages.size() - 20, messages.size());
                    messages.clear();
                    messages.addAll(systemMsg);
                    messages.addAll(recentMsg);
                }

                if (appLogService != null) {
                    appLogService.log("INFO", "AI", "流式响应完成",
                            "回答长度=" + fullResponse.length()
                                    + " 字符; 回答摘要: " + truncate(fullResponse.toString(), 400));
                }
                emitter.send(SseEmitter.event().name("done").data(""));
                emitter.complete();

            } catch (Exception e) {
                if (appLogService != null) {
                    appLogService.log("ERROR", "AI", "SSE流式响应异常",
                            e.getMessage() + (e.getCause() != null ? "; cause: " + e.getCause().getMessage() : ""));
                }
                System.err.println("SSE流式响应错误: " + e.getMessage());
                try {
                    emitter.send(SseEmitter.event().name("error").data("服务错误: " + e.getMessage()));
                } catch (IOException ioException) {
                    // 忽略
                }
                emitter.completeWithError(e);
            } finally {
                if (reader != null) {
                    try { reader.close(); } catch (IOException e) { }
                }
                if (connection != null) {
                    connection.disconnect();
                }
            }
        });

        return emitter;
    }

    /**
     * 传统同步AI对话接口（保留兼容）
     * 需要VIP权限或管理员
     */
    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody Map<String, Object> request) {
        // VIP权限检查
        if (!checkVipAccess()) {
            return Result.error(403, "VIP权限不足，请联系管理员升级VIP");
        }

        try {
            String userMessage = (String) request.get("message");
            String sessionId = (String) request.getOrDefault("sessionId", "default");

            if (userMessage == null || userMessage.trim().isEmpty()) {
                return Result.error(400, "消息不能为空");
            }

            // 获取或创建会话上下文
            List<Map<String, String>> messages = sessionContext.computeIfAbsent(sessionId, k -> {
                List<Map<String, String>> initMessages = new ArrayList<>();
                Map<String, String> systemMsg = new HashMap<>();
                systemMsg.put("role", "system");
                systemMsg.put("content", SYSTEM_PROMPT);
                initMessages.add(systemMsg);
                return initMessages;
            });

            // 添加用户消息
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            // 调用DeepSeek API
            List<Map<String, String>> contextSnapshot = cloneMessages(messages);
            String response = callDeepSeekApi(contextSnapshot);

            // 添加AI回复到上下文
            Map<String, String> assistantMsg = new HashMap<>();
            assistantMsg.put("role", "assistant");
            assistantMsg.put("content", response);
            messages.add(assistantMsg);

            // 限制上下文长度（保留最近20条消息）
            if (messages.size() > 21) { // 1条system + 20条对话
                List<Map<String, String>> systemMsg = messages.subList(0, 1);
                List<Map<String, String>> recentMsg = messages.subList(messages.size() - 20, messages.size());
                messages.clear();
                messages.addAll(systemMsg);
                messages.addAll(recentMsg);
            }

            if (appLogService != null) {
                appLogService.log("INFO", "AI", "同步对话成功",
                        "sessionId=" + sessionId + ", 回复长度=" + (response != null ? response.length() : 0) + " 字符");
            }
            Map<String, Object> result = new HashMap<>();
            result.put("reply", response);
            result.put("sessionId", sessionId);

            return Result.success("获取回复成功", result);

        } catch (Exception e) {
            if (appLogService != null) {
                appLogService.log("ERROR", "AI", "同步对话失败", e.getMessage());
            }
            e.printStackTrace();
            return Result.error(500, "AI服务调用失败: " + e.getMessage());
        }
    }

    private static String truncate(String s, int maxLen) {
        if (s == null) return "";
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen) + "...";
    }

    /**
     * 调用DeepSeek API
     */
    private String callDeepSeekApi(List<Map<String, String>> contextMessages) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat"); // 使用普通聊天模型
            requestBody.put("messages", contextMessages);
            requestBody.put("max_tokens", 4096);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    String content = (String) message.get("content");
                    return content;
                }
            }

            return "抱歉，我现在无法回答您的问题，请稍后再试。";
        } catch (Exception e) {
            System.err.println("DeepSeek API 调用失败: " + e.getMessage());
            e.printStackTrace();
            return "抱歉，AI服务暂时不可用，请稍后再试。错误信息: " + e.getMessage();
        }
    }

    /**
     * 复制上下文，避免异步调用中被并发修改
     */
    private List<Map<String, String>> cloneMessages(List<Map<String, String>> source) {
        List<Map<String, String>> copy = new ArrayList<>(source.size());
        for (Map<String, String> message : source) {
            copy.add(new HashMap<>(message));
        }
        return copy;
    }

    /**
     * 清除会话上下文
     */
    @PostMapping("/clear")
    public Result<String> clearSession(@RequestBody Map<String, String> request) {
        String sessionId = request.getOrDefault("sessionId", "default");
        sessionContext.remove(sessionId);
        return Result.success("会话已清除", sessionId);
    }

    /**
     * 获取会话历史
     */
    @GetMapping("/history/{sessionId}")
    public Result<List<Map<String, String>>> getHistory(@PathVariable String sessionId) {
        List<Map<String, String>> messages = sessionContext.getOrDefault(sessionId, new ArrayList<>());
        return Result.success("获取成功", messages);
    }
}
