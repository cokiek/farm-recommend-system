<template>
  <div id="app">
    <!-- 路由视图：根据URL显示对应的页面组件 -->
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  overflow-x: hidden;
}

#app {
  font-family: "Microsoft YaHei", "PingFang SC", Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #333;
  min-height: 100vh;
}

/* 滚动条美化 */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 3px;
}

::-webkit-scrollbar-thumb:hover {
  background: #909399;
}

::-webkit-scrollbar-track {
  background: #f5f7fa;
}

/* Element UI 组件全局样式优化 */
.el-card {
  border-radius: 8px !important;
}

.el-button {
  border-radius: 4px !important;
}

.el-input__inner {
  border-radius: 4px !important;
}

.el-select .el-input__inner {
  border-radius: 4px !important;
}

.el-table {
  border-radius: 8px !important;
  overflow: hidden;
}

.el-dialog {
  border-radius: 12px !important;
}

.el-dialog__header {
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
}

.el-dialog__footer {
  border-top: 1px solid #ebeef5;
  padding-top: 15px;
}

/* 消息框美化 */
.el-message {
  border-radius: 8px !important;
}

/* 通用过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter,
.fade-leave-to {
  opacity: 0;
}
</style>
