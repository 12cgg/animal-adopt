<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 侧边栏菜单数据 - 只包含现有路由
const menuItems = [
  {
    path: '/home',
    name: '动物领养区',
    icon: '🐾'
  },
  {
    path:'/progress',
    name:'领养申请进程',
    icon: '📋'
  },
  {
    path:'/Conversation',
    name:'聊天室',
    icon: '💬'
  },
  {
    path:'/my',
    name:'我的',
    icon: '👤'
  }
]

// 当前激活的菜单项
const currentPath = computed(() => router.currentRoute.value.path)
</script>

<template>
  <div class="sidebar">
    <div class="sidebar-header">
      <h2>宠物领养网站</h2>
      <p>让爱有家可归</p>
    </div>
    <div class="sidebar-menu">
      <div
          v-for="item in menuItems"
          :key="item.path"
          class="menu-item"
          :class="{ active: currentPath === item.path }"
          @click="router.push(item.path)"
      >
        <span class="menu-icon">{{ item.icon }}</span>
        <span class="menu-text">{{ item.name }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.sidebar {
  width: 220px;
  height: 100vh;
  background-color: #ffffff;
  color: #333;
  position: fixed;
  left: 0;
  top: 0;
  overflow-y: auto;
  box-shadow: 2px 0 6px rgba(0, 0, 0, 0.06);
}

.sidebar-header {
  padding: 28px 20px;
  text-align: center;
  background-color: #ffffff;
  border-bottom: 1px solid #f0f0f0;
}

.sidebar-header h2 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  letter-spacing: 1px;
}

.sidebar-header p {
  margin: 0;
  font-size: 12px;
  font-weight: 600;
  color: #aca9a9;
  letter-spacing: 1px;
}

.sidebar-menu {
  padding: 20px 15px;
}

.menu-item {
  display: flex;
  align-items: center;
  height: 46px;
  padding: 0 16px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.25s ease;
  color: #666;
  border-radius: 8px;
  font-size: 14px;
}

.menu-item:hover {
  background-color: #f7f9fc;
  color: #333;
}

.menu-item.active {
  background-color: #e8f4f8;
  color: #00a0e9;
  font-weight: 500;
}

.menu-icon {
  font-size: 18px;
  margin-right: 12px;
}

.menu-text {
  flex: 1;
}

/* 滚动条美化 */
.sidebar::-webkit-scrollbar {
  width: 5px;
}

.sidebar::-webkit-scrollbar-track {
  background: transparent;
}

.sidebar::-webkit-scrollbar-thumb {
  background: #e0e0e0;
  border-radius: 3px;
}

.sidebar::-webkit-scrollbar-thumb:hover {
  background: #c0c0c0;
}
</style>