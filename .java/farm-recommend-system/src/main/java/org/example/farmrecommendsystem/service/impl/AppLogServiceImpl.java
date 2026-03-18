package org.example.farmrecommendsystem.service.impl;

import org.example.farmrecommendsystem.dto.AppLogEntry;
import org.example.farmrecommendsystem.service.AppLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.stream.Collectors;

/**
 * 内存环形缓冲日志，只保留最近 N 条，供管理员查看
 */
@Service
public class AppLogServiceImpl implements AppLogService {

    private static final int MAX_ENTRIES = 1000;

    private final Deque<AppLogEntry> store = new ConcurrentLinkedDeque<>();

    @Override
    public void log(String level, String module, String message, String detail) {
        AppLogEntry entry = new AppLogEntry(
                LocalDateTime.now(),
                level == null ? "INFO" : level,
                module == null ? "SYS" : module,
                message == null ? "" : message,
                detail == null ? "" : detail
        );
        store.addLast(entry);
        while (store.size() > MAX_ENTRIES) {
            store.pollFirst();
        }
    }

    @Override
    public Map<String, Object> getLogs(int page, int pageSize, String level, String module) {
        List<AppLogEntry> list = new ArrayList<>(store);
        // 按时间倒序（最新的在前）
        list.sort((a, b) -> b.getTime().compareTo(a.getTime()));

        if (level != null && !level.trim().isEmpty()) {
            list = list.stream().filter(e -> level.equals(e.getLevel())).collect(Collectors.toList());
        }
        if (module != null && !module.trim().isEmpty()) {
            list = list.stream().filter(e -> module.equals(e.getModule())).collect(Collectors.toList());
        }

        int total = list.size();
        int from = Math.max(0, (page - 1) * pageSize);
        int to = Math.min(list.size(), from + pageSize);
        List<AppLogEntry> pageList = from < to ? list.subList(from, to) : Collections.emptyList();

        Map<String, Object> result = new HashMap<>(2);
        result.put("list", pageList);
        result.put("total", total);
        return result;
    }
}
