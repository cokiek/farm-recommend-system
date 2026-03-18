import request from '@/utils/request'

// AI对话（同步）
export function chatWithAI(data) {
  return request({
    url: '/api/ai/chat',
    method: 'post',
    data
  })
}

/**
 * AI对话（流式 SSE）
 * 使用相对路径，开发时经 devServer 代理到后端，保证 SSE 边收边显。
 */
export function chatWithAIStream(message, sessionId, onMessage, onDone, onError, onThinking) {
  const params = new URLSearchParams()
  params.set('message', message)
  params.set('sessionId', sessionId || 'default')
  const url = `/api/ai/chat/stream?${params.toString()}`

  return new Promise((resolve, reject) => {
    let settled = false
    let eventName = 'message'

    function finish() {
      if (settled) return
      settled = true
      if (onDone) onDone()
      resolve(null)
    }

    fetch(url, {
      method: 'GET',
      headers: {
        Accept: 'text/event-stream',
        'Cache-Control': 'no-cache',
        Connection: 'keep-alive'
      }
    })
      .then(response => {
        if (!response.ok) {
          throw new Error(`HTTP ${response.status}`)
        }
        const reader = response.body.getReader()
        const decoder = new TextDecoder()
        let buffer = ''

        function processLine(line) {
          const t = line.trim()
          if (!t) return
          if (t.startsWith('event:')) {
            eventName = t.substring(6).trim()
            return
          }
          if (t.startsWith('data:') || t.startsWith('data :')) {
            const data = t.replace(/^data:\s*/, '').replace(/^data\s*:\s*/, '').trim()
            if (data === '[DONE]' || eventName === 'done') {
              finish()
              return
            }
            if (eventName === 'thinking' && onThinking) {
              onThinking(data)
            } else if (eventName === 'message' && onMessage) {
              onMessage(data)
            } else if (eventName === 'error' && onError) {
              onError(new Error(data))
              settled = true
            }
          }
        }

        function read() {
          reader.read().then(({ done, value }) => {
            if (done || settled) {
              if (!settled) finish()
              return
            }
            buffer += decoder.decode(value, { stream: true })
            const lines = buffer.split('\n')
            buffer = lines.pop() ?? ''
            for (const line of lines) {
              processLine(line)
              if (settled) return
            }
            read()
          }).catch(err => {
            if (!settled && onError) onError(err)
            settled = true
            reject(err)
          })
        }

        read()
      })
      .catch(err => {
        if (onError) onError(err)
        reject(err)
      })
  })
}

// 清除会话
export function clearSession(data) {
  return request({
    url: '/api/ai/clear',
    method: 'post',
    data
  })
}

// 获取会话历史
export function getHistory(sessionId) {
  return request({
    url: `/api/ai/history/${sessionId}`,
    method: 'get'
  })
}
