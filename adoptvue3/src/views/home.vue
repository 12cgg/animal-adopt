<template>
  <div class="page">
    <div class="card">
      <h1>欢迎来到动物领养系统</h1>

      <div class="user-info" v-if="user">
        <div>当前用户：{{ displayName }}</div>
        <div v-if="user.email" style="margin-top:6px">邮箱：{{ user.email }}</div>
      </div>

      <div v-else class="user-info">
        <div>未检测到用户信息（未登录或用户信息未缓存）</div>
      </div>

      <div class="actions" style="margin-top:16px">
        <el-button type="primary" @click="logout">退出登录</el-button>
        <router-link class="link" to="/" style="margin-left:12px">返回登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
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

function logout() {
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
</script>

<style scoped>
.page{
  display:flex;
  align-items:center;
  justify-content:center;
  min-height:80vh;
  padding:20px;
}
.card{
  width:100%;
  max-width:820px;
  background:#fff;
  border-radius:8px;
  box-shadow:0 6px 18px rgba(0,0,0,0.08);
  padding:24px;
  box-sizing:border-box;
}
h1{
  margin:0 0 12px 0;
  font-size:20px;
}
.user-info{
  margin-top:8px;
  color:#333;
  font-size:14px;
}
.actions{
  display:flex;
  align-items:center;
  margin-top:16px;
}
.link{
  font-size:13px;
  color:#409eff;
  text-decoration:none;
}
@media (max-width:480px){
  .card{ padding:16px; }
}
</style>