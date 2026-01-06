<script setup>
import {ref, computed, onMounted} from 'vue'
import { useRouter } from 'vue-router'
import axios from "axios";
import {ElMessage} from "element-plus";

const router = useRouter()

// 侧边栏菜单数据 - 只包含现有路由
const menuItems = [
  {
    path: '/home',
    name: '动物领养区',
    icon: '🐾' // 或者使用 Element Plus 图标
  },
  {
    path: '/seller',
    name: '商家中心',
    icon: '🏪'
  },
  {
    path: '/progress',
    name: '领养申请进程',
    icon: '📋'
  },
  {
    path: '/Conversation',
    name: '聊天室',
    icon: '💬'
  },
  {
    path: '/my',
    name: '我的',
    icon: '👤'
  }
]

// 当前激活的菜单项
const currentPath = computed(() => router.currentRoute.value.path)
const user = ref(null)

// 从 localStorage 或 sessionStorage 中尝试读取已缓存的用户信息
onMounted(() => {
  try {
    const raw = localStorage.getItem('auth_user') || sessionStorage.getItem('auth_user')
    if (raw) {
      // 尝试解析 JSON，若失败则设置为 null
      user.value = JSON.parse(raw)
    }
  } catch (e) {
    user.value = null
  }
})

// 计算用于显示的用户名（优先 username，再 name，再 email）
const displayName = computed(() => {
  if (!user.value) return '匿名'
  return user.value.username || user.value.name || user.value.email || '匿名'
})

async function logout() {
  try {
    // 调用后端登出API清理服务器端状态
    await axios.post('/auth/logout')
  } catch (error) {
    console.error('登出API调用失败:', error)
    // 即使API调用失败，也要清理本地状态
  }
  
  // 清除存储的 token / user
  try {
    localStorage.removeItem('auth_token')
    sessionStorage.removeItem('auth_token')
    localStorage.removeItem('auth_user')
    sessionStorage.removeItem('auth_user')
  } catch (e) {
    // ignore
  }

  // 清除 axios 默认 header
  try {
    delete axios.defaults.headers.common['Authorization']
  } catch (e) {
    // ignore
  }

  ElMessage.success('已退出登录')

  // 跳回登录页（不保留 redirect）
  router.replace({ path: '/', query: {} })
}

// 获取当前用户头像
const getUserAvatar = () => {
  try {
    // 尝试从localStorage获取用户信息
    let userStr = localStorage.getItem('auth_user')
    if (!userStr) {
      // 尝试从sessionStorage获取用户信息
      userStr = sessionStorage.getItem('auth_user')
    }
    
    if (userStr) {
      const user = JSON.parse(userStr)
      // 如果用户有头像，返回头像URL，否则返回默认头像
      let avatarUrl = user?.profilePic || '/uploads/avatars/1.png'
      
      // 如果是默认头像，直接返回
      if (avatarUrl === '/uploads/avatars/1.png') {
        return avatarUrl
      }
      
      // 如果不是默认头像，添加时间戳防止缓存
      const timestamp = new Date().getTime()
      // 如果URL中已经包含查询参数，使用&连接，否则使用?
      const separator = avatarUrl.includes('?') ? '&' : '?'
      return `${avatarUrl}${separator}t=${timestamp}`
    }
  } catch (e) {
    console.error('获取用户头像失败:', e)
  }
  
  // 如果获取失败，返回默认头像
  return '/uploads/avatars/1.png'
}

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
    <div class="user-info">
      <div class="user-avatar-info">
        <img :src="getUserAvatar()" alt="用户头像" class="sidebar-avatar" />
        <p>当前用户：{{ displayName }}</p>
      </div>
    </div>
    <div class="actions">
      <el-button type="primary" @click="logout">退出登录</el-button>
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
  border-bottom: 1px solid #f0f0f0;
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

.user-info {
  padding: 12px 31px;
  color: #666;
  font-size: 14px;
  border-bottom: 1px solid #f0f0f0;
}

.user-info p {
  margin: 0;
  font-weight: 500;
}

.user-avatar-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sidebar-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e0e0e0;
}

.actions {
  padding: 20px 15px;
  display: flex;
  align-items: center;
}

.actions .el-button {
  width: 100%;
}

</style>