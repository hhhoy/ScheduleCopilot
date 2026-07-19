<!-- ==================== 文件路径：frontend/src/App.vue ==================== -->

<template>
  <router-view />
</template>

<script setup lang="ts">
// 根组件 —— 仅作为路由出口，所有页面逻辑在各视图组件中实现
</script>

<style>
/* ===== 全局样式重置 ===== */
*,
*::before,
*::after {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html,
body {
  height: 100%;
  width: 100%;
}

/* 系统字体栈：优先使用系统原生字体，提供最佳渲染性能 */
body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  font-size: 14px;
  color: #333;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

#app {
  height: 100%;
}
</style>
