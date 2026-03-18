module.exports = defineConfig({
  transpileDependencies: true,
  // 生产环境构建时设置 API 基础路径为 /api（通过 Nginx 代理）
  publicPath: process.env.NODE_ENV === 'production' ? '/' : '/',
  devServer: {
    port: 8081,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        onProxyRes(proxyRes) {
          // 流式接口不缓冲，保证 SSE 逐块到达前端
          if (proxyRes.headers['content-type']?.includes('text/event-stream')) {
            proxyRes.headers['cache-control'] = 'no-cache'
            proxyRes.headers['x-no-compression'] = '1'
          }
        }
      }
    }
  }
})
