<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Sidebar from './components/Sidebar.vue'
import SellSidebar from './components/SellSidebar.vue'

const route = useRoute()
const isLoginPage = computed(() => ['/login', '/register'].includes(route.path))
const userType = computed(() => localStorage.getItem('user_type') || 'USER')

// 根据用户类型决定使用哪个侧边栏
const CurrentSidebar = computed(() => {
  return userType.value === 'SELLER' ? SellSidebar : Sidebar
})

const showSidebar = computed(() => {
  // 不在登录/注册页面显示侧边栏
  if (isLoginPage.value) return false
  // 在根路径也不显示侧边栏
  if (route.path === '/') return false
  // 其他页面都显示侧边栏
  return true
})
</script>

<template>
  <div class="app-container">
    <component v-if="showSidebar" :is="CurrentSidebar" />
    <div class="main-content" :class="{ 'with-sidebar': showSidebar }">
      <router-view />
    </div>
  </div>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: Arial, sans-serif;
  background-color: #f5f7fa;
}

.app-container {
  display: flex;
  min-height: 100vh;
}

.main-content {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}

.main-content.with-sidebar {
  margin-left: 220px; /* 与侧边栏宽度一致 */
}
</style>