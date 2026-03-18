<template>
  <div class="ai-assistant-container">
    <div class="chat-wrapper">
      <!-- 聊天头部 -->
      <div class="chat-header">
        <div class="header-left">
          <div class="ai-avatar-wrapper">
            <img src="https://cdn-icons-png.flaticon.com/512/2917/2917995.png" alt="AI" class="ai-avatar" />
            <span class="status-indicator"></span>
          </div>
          <div class="header-info">
            <h3>智慧农业助手</h3>
            <span class="status-text">AI智能回复中</span>
          </div>
        </div>
        <div class="header-right">
          <el-button size="small" icon="el-icon-refresh-right" @click="clearChat">新建对话</el-button>
        </div>
      </div>

      <!-- 聊天内容区域 -->
      <div class="chat-messages" ref="chatContainer">
        <!-- 欢迎消息 -->
        <div v-if="messages.length === 0" class="welcome-section">
          <div class="welcome-card">
            <div class="welcome-icon-wrapper">
              <img src="https://cdn-icons-png.flaticon.com/512/2917/2917995.png" alt="welcome" class="welcome-icon" />
            </div>
            <h2>您好，我是智慧农业助手</h2>
            <p>我可以帮您解决农业生产中的各类问题</p>

            <!-- 快捷问题 -->
            <div class="quick-questions">
              <span class="quick-label">试试这样问：</span>
              <div class="quick-tags">
                <el-tag
                  v-for="(q, index) in quickQuestions"
                  :key="index"
                  effect="plain"
                  class="quick-tag"
                  @click="askQuickQuestion(q)"
                >
                  {{ q }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>

        <!-- 消息列表 -->
        <div v-for="(msg, index) in messages" :key="index" class="message-item" :class="msg.role">
          <div class="message-avatar">
            <img v-if="msg.role === 'user'" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" alt="user" />
            <img v-else src="https://cdn-icons-png.flaticon.com/512/2917/2917995.png" alt="AI" />
          </div>
          <div class="message-content">
            <!-- 思考过程显示 -->
            <div v-if="msg.thinking" class="thinking-bubble">
              <div class="thinking-header">
                <i class="el-icon-loading"></i>
                <span>思考中...</span>
              </div>
              <div class="thinking-content" v-text="escapeHtml(msg.thinking)"></div>
            </div>
            <div class="message-bubble" :class="{ streaming: msg.streaming }">
              <div v-if="msg.role === 'assistant' && msg.streaming" class="typing-indicator">
                <span></span><span></span><span></span>
              </div>
              <!-- 流式输出时显示原始文本，完成后渲染 Markdown -->
              <span v-if="msg.streaming" class="raw-content" v-text="escapeHtml(msg.content)"></span>
              <span v-else v-html="formatMessage(msg.content)"></span>
              <span v-if="msg.streaming" class="cursor-blink">|</span>
            </div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="chat-input-area">
        <div class="input-wrapper">
          <el-input
            v-model="userInput"
            type="textarea"
            :rows="2"
            placeholder="请输入您的问题，例如：水稻条纹叶枯病如何防治？"
            @keydown.enter.exact.prevent="sendMessage"
            :disabled="isLoading"
            resize="none"
          ></el-input>
        </div>
        <el-button
          type="primary"
          :loading="isLoading"
          :disabled="!userInput.trim() || isLoading"
          @click="sendMessage"
          class="send-btn"
        >
          <i v-if="!isLoading" class="el-icon-s-promotion"></i>
          {{ isLoading ? '思考中...' : '发送' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<script>
import { chatWithAIStream, chatWithAI, clearSession } from '@/api/ai'
import MarkdownIt from 'markdown-it'

// 创建 markdown-it 实例，启用代码高亮和GFM支持
const md = new MarkdownIt({
  html: false,           // 禁止原始HTML，防止XSS
  linkify: true,         // 自动转换URL为链接
  typographer: true,     // 启用排版美化
  breaks: true           // 允许换行
})

export default {
  name: 'AIAssistant',
  data() {
    return {
      userInput: '',
      messages: [],
      isLoading: false,
      sessionId: this.generateSessionId(),
      quickQuestions: [
        '水稻条纹叶枯病如何防治？',
        '番茄着色不良怎么办？',
        '小麦赤霉病最佳防治时间？',
        '有机肥如何使用更有效？'
      ]
    }
  },
  methods: {
    generateSessionId() {
      return 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    },

    // 发送消息
    async sendMessage() {
      if (!this.userInput.trim() || this.isLoading) return

      const userMessage = this.userInput.trim()
      this.userInput = ''

      // 添加用户消息
      this.messages.push({
        role: 'user',
        content: userMessage,
        time: this.formatTime(new Date()),
        streaming: false
      })

      // 添加AI消息占位
      const aiMessageIndex = this.messages.push({
        role: 'assistant',
        content: '',
        thinking: '', // 思考过程
        time: this.formatTime(new Date()),
        streaming: true
      }) - 1

      // 滚动到底部
      this.$nextTick(() => {
        this.scrollToBottom()
      })

      this.isLoading = true

      // 打字机：每帧只从 buffer 取少量字显示，避免“等很久后整段一起出来”
      let streamBuffer = ''
      let streamEnded = false
      const displayIntervalMs = 40
      const charsPerTick = 2
      let displayTimer = null
      const flushDisplay = () => {
        if (streamBuffer === '') {
          if (streamEnded) {
            stopDisplayTimer()
            this.$set(this.messages[aiMessageIndex], 'streaming', false)
            this.isLoading = false
            this.$nextTick(() => this.scrollToBottom())
          }
          return
        }
        const msg = this.messages[aiMessageIndex]
        if (!msg || msg.role !== 'assistant') return
        const toShow = streamBuffer.slice(0, charsPerTick)
        streamBuffer = streamBuffer.slice(charsPerTick)
        this.$set(this.messages[aiMessageIndex], 'content', (msg.content || '') + toShow)
        this.$nextTick(() => this.scrollToBottom())
        if (streamBuffer === '' && streamEnded) {
          stopDisplayTimer()
          this.$set(this.messages[aiMessageIndex], 'streaming', false)
          this.isLoading = false
          this.$nextTick(() => this.scrollToBottom())
        }
      }
      const startDisplayTimer = () => {
        if (displayTimer) return
        displayTimer = setInterval(flushDisplay, displayIntervalMs)
      }
      const stopDisplayTimer = () => {
        if (displayTimer) {
          clearInterval(displayTimer)
          displayTimer = null
        }
      }

      try {
        await chatWithAIStream(
          userMessage,
          this.sessionId,
          (chunk) => {
            streamBuffer += chunk
            startDisplayTimer()
          },
          () => {
            streamEnded = true
            const msg = this.messages[aiMessageIndex]
            if (streamBuffer === '' && (!msg.content || !String(msg.content).trim())) {
              stopDisplayTimer()
              this.$set(this.messages[aiMessageIndex], 'streaming', false)
              this.$set(this.messages[aiMessageIndex], 'content', '未收到有效回复，正在尝试同步获取…')
              this.trySyncFallback(aiMessageIndex, userMessage)
              return
            }
            if (streamBuffer === '') {
              stopDisplayTimer()
              this.$set(this.messages[aiMessageIndex], 'streaming', false)
              this.isLoading = false
              this.$nextTick(() => this.scrollToBottom())
            }
          },
          (error) => {
            stopDisplayTimer()
            console.error('AI对话错误:', error)
            this.$set(this.messages[aiMessageIndex], 'content', '抱歉，我遇到了一些问题，请稍后再试。')
            this.$set(this.messages[aiMessageIndex], 'streaming', false)
            this.isLoading = false
            this.$message.error('网络错误，请检查网络连接')
          },
          // 思考过程
          (thinking) => {
            const msg = this.messages[aiMessageIndex]
            this.$set(this.messages[aiMessageIndex], 'thinking', (msg.thinking || '') + thinking)
            this.$nextTick(() => this.scrollToBottom())
          }
        )
      } catch (error) {
        if (typeof stopDisplayTimer === 'function') stopDisplayTimer()
        console.error('AI对话异常:', error)
        this.$set(this.messages[aiMessageIndex], 'content', '抱歉，网络连接出现问题，请检查网络后重试。')
        this.$set(this.messages[aiMessageIndex], 'streaming', false)
        this.isLoading = false
      }
    },

    // 流式无内容时用同步接口兜底
    async trySyncFallback(aiMessageIndex, userMessage) {
      try {
        const res = await chatWithAI({
          message: userMessage,
          sessionId: this.sessionId
        })
        if (res && res.data && res.data.reply) {
          this.messages[aiMessageIndex].content = res.data.reply
        } else {
          this.messages[aiMessageIndex].content = '抱歉，未能获取回复，请稍后重试。'
        }
      } catch (e) {
        console.error('同步兜底失败:', e)
        this.messages[aiMessageIndex].content = '抱歉，服务暂时不可用，请检查网络或稍后重试。'
      }
      this.messages[aiMessageIndex].streaming = false
      this.isLoading = false
      this.$nextTick(() => this.scrollToBottom())
    },

    // 点击快捷问题
    askQuickQuestion(question) {
      this.userInput = question
      this.sendMessage()
    },

    // 清空对话
    async clearChat() {
      try {
        await this.$confirm('确定要开始新对话吗？当前对话将被清除。', '提示', {
          type: 'warning'
        })

        try {
          await clearSession({ sessionId: this.sessionId })
        } catch (e) {
          // 忽略后端错误
        }

        this.messages = []
        this.sessionId = this.generateSessionId()
        this.$message.success('已开启新对话')
      } catch (error) {
        if (error === 'cancel' || (error && error === 'close')) {
          return
        }
        console.error('清空对话失败:', error)
      }
    },

    scrollToBottom() {
      const container = this.$refs.chatContainer
      if (container) {
        container.scrollTop = container.scrollHeight
      }
    },

    formatMessage(content) {
      if (!content) return ''
      // 先转义HTML特殊字符（防止XSS），然后解析Markdown
      const escaped = content
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
      // 解析Markdown
      return md.render(escaped)
    },

    // 转义HTML特殊字符（流式输出时使用）
    escapeHtml(text) {
      if (!text) return ''
      return text
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
    },

    formatTime(date) {
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${hours}:${minutes}`
    }
  }
}
</script>

<style scoped>
.ai-assistant-container {
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 50%, #0f3460 100%);
  position: relative;
  overflow: hidden;
}

.ai-assistant-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(circle at 20% 80%, rgba(102, 126, 234, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(118, 75, 162, 0.15) 0%, transparent 50%);
  pointer-events: none;
}

.chat-wrapper {
  width: 100%;
  max-width: 900px;
  height: 85vh;
  background: #ffffff;
  border-radius: 20px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.4);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

/* 聊天头部 */
.chat-header {
  padding: 16px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
}

.ai-avatar-wrapper {
  position: relative;
  margin-right: 14px;
}

.ai-avatar {
  width: 46px;
  height: 46px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.5);
  object-fit: cover;
}

.status-indicator {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  background: #52c41a;
  border-radius: 50%;
  border: 2px solid #fff;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { box-shadow: 0 0 0 0 rgba(82, 196, 26, 0.4); }
  50% { box-shadow: 0 0 0 6px rgba(82, 196, 26, 0); }
}

.header-info h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.status-text {
  font-size: 12px;
  opacity: 0.85;
  display: block;
  margin-top: 2px;
}

.header-right .el-button {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  border-radius: 20px;
  transition: all 0.3s;
}

.header-right .el-button:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-1px);
}

/* 聊天消息区域 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: #f8fafc;
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100%;
}

.welcome-card {
  text-align: center;
  padding: 30px;
  background: linear-gradient(135deg, #f0f4ff 0%, #fdf2ff 100%);
  border-radius: 20px;
  max-width: 500px;
  box-shadow: 0 4px 20px rgba(102, 126, 234, 0.1);
}

.welcome-icon-wrapper {
  margin-bottom: 20px;
}

.welcome-icon {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  box-shadow: 0 8px 30px rgba(102, 126, 234, 0.25);
}

.welcome-card h2 {
  color: #1a1a2e;
  margin-bottom: 12px;
  font-size: 24px;
}

.welcome-card > p {
  color: #606266;
  margin-bottom: 24px;
  font-size: 15px;
}

.quick-questions {
  text-align: left;
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.quick-label {
  display: block;
  color: #909399;
  font-size: 13px;
  margin-bottom: 12px;
}

.quick-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.quick-tag {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 20px;
  padding: 8px 16px;
  font-size: 13px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
}

.quick-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

/* 消息项 */
.message-item {
  display: flex;
  margin-bottom: 20px;
  animation: messageIn 0.3s ease-out;
}

@keyframes messageIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-content {
  max-width: 75%;
  margin: 0 12px;
  display: flex;
  flex-direction: column;
}

.message-item.user .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 18px;
  line-height: 1.7;
  word-wrap: break-word;
  font-size: 14px;
  position: relative;
  white-space: pre-wrap;
}

.message-item.assistant .message-bubble {
  background: #fff;
  color: #303133;
  border: 1px solid #e8e8e8;
  border-top-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

/* 思考过程气泡样式 */
.thinking-bubble {
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7eb 100%);
  border: 1px dashed #c0c4cc;
  border-radius: 12px;
  padding: 12px 16px;
  margin-bottom: 10px;
  max-width: 90%;
}

.thinking-header {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #909399;
  font-size: 12px;
  margin-bottom: 8px;
}

.thinking-header i {
  font-size: 14px;
}

.thinking-content {
  color: #606266;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
  font-family: 'Consolas', 'Monaco', monospace;
}

.message-item.user .message-bubble {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-top-right-radius: 4px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

/* 打字动画 */
.typing-indicator {
  display: inline-flex;
  gap: 4px;
  margin-right: 8px;
}

.typing-indicator span {
  width: 6px;
  height: 6px;
  background: #667eea;
  border-radius: 50%;
  animation: typingBounce 1.4s infinite ease-in-out both;
}

.typing-indicator span:nth-child(1) { animation-delay: -0.32s; }
.typing-indicator span:nth-child(2) { animation-delay: -0.16s; }
.typing-indicator span:nth-child(3) { animation-delay: 0s; }

@keyframes typingBounce {
  0%, 80%, 100% { transform: scale(0.6); opacity: 0.5; }
  40% { transform: scale(1); opacity: 1; }
}

.cursor-blink {
  display: inline-block;
  animation: blink 1s infinite;
  color: #667eea;
  font-weight: bold;
}

@keyframes blink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

.message-time {
  font-size: 11px;
  color: #bbb;
  margin-top: 6px;
  padding: 0 4px;
}

/* 输入区域 */
.chat-input-area {
  padding: 16px 20px;
  background: #fff;
  border-top: 1px solid #eee;
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.input-wrapper {
  flex: 1;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #ddd;
  transition: border-color 0.3s;
}

.input-wrapper:focus-within {
  border-color: #667eea;
}

.chat-input-area .el-textarea {
  font-size: 14px;
}

.chat-input-area .el-textarea >>> .el-textarea__inner {
  border: none;
  border-radius: 0;
  resize: none;
  padding: 12px;
  line-height: 1.6;
}

.chat-input-area .el-textarea >>> .el-textarea__inner:focus {
  box-shadow: none;
}

.send-btn {
  height: 60px;
  padding: 0 28px;
  font-size: 15px;
  font-weight: 500;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 30px;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 6px;
}

.send-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.send-btn:disabled {
  background: #c0c4cc;
  opacity: 0.6;
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #a1a1a1;
}

/* Markdown 渲染样式 */
.message-bubble >>> h1,
.message-bubble >>> h2,
.message-bubble >>> h3,
.message-bubble >>> h4 {
  margin: 12px 0 8px;
  font-weight: 600;
  color: #1a1a2e;
}

.message-bubble >>> h1 { font-size: 1.4em; }
.message-bubble >>> h2 { font-size: 1.25em; }
.message-bubble >>> h3 { font-size: 1.1em; }
.message-bubble >>> h4 { font-size: 1em; }

.message-bubble >>> p {
  margin: 8px 0;
  line-height: 1.7;
}

.message-bubble >>> ul,
.message-bubble >>> ol {
  padding-left: 20px;
  margin: 8px 0;
}

.message-bubble >>> li {
  margin: 4px 0;
  line-height: 1.6;
}

.message-bubble >>> code {
  background: #f0f2f5;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 0.9em;
  color: #e6a23c;
}

.message-bubble >>> pre {
  background: #1e1e1e;
  border-radius: 8px;
  padding: 12px;
  margin: 10px 0;
  overflow-x: auto;
}

.message-bubble >>> pre code {
  background: transparent;
  padding: 0;
  color: #d4d4d4;
  font-size: 13px;
  line-height: 1.5;
}

.message-bubble >>> blockquote {
  border-left: 3px solid #667eea;
  margin: 10px 0;
  padding: 8px 16px;
  background: #f5f7fa;
  color: #606266;
}

.message-bubble >>> a {
  color: #667eea;
  text-decoration: none;
}

.message-bubble >>> a:hover {
  text-decoration: underline;
}

.message-bubble >>> table {
  border-collapse: collapse;
  width: 100%;
  margin: 10px 0;
}

.message-bubble >>> th,
.message-bubble >>> td {
  border: 1px solid #e8e8e8;
  padding: 8px 12px;
  text-align: left;
}

.message-bubble >>> th {
  background: #f5f7fa;
  font-weight: 600;
}

.message-bubble >>> hr {
  border: none;
  border-top: 1px solid #e8e8e8;
  margin: 16px 0;
}

.message-bubble >>> strong {
  font-weight: 600;
  color: #1a1a2e;
}
</style>
