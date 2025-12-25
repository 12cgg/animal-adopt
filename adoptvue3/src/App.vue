<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import Sidebar from './components/Sidebar.vue'

const route = useRoute()
const isLoginPage = computed(() => ['/login', '/register'].includes(route.path))
</script>

<template>
  <div class="app-container">
    <Sidebar v-if="!isLoginPage" />
    <div class="main-content" :class="{ 'with-sidebar': !isLoginPage }">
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
  margin-left: 200px;
}
</style>