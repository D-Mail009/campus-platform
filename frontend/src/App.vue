<template>
  <div>
    <div v-if="$route.path !== '/login' && $route.path !== '/register'">
      <NavBar />
    </div>
    <router-view />
  </div>
</template>

<script setup>
import NavBar from './components/NavBar.vue'
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  margin: 0;
  padding: 0;
  width: 100%;
  min-height: 100vh;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Text', 'SF Pro Display',
    'Helvetica Neue', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei',
    sans-serif;
  background-color: #f5f5f7;
}

a {
  color: #0071e3;
  text-decoration: none;
  transition: color 0.3s;
}

a:hover {
  color: #2997ff;
  text-decoration: underline;
}
</style>
