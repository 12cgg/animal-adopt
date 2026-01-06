<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import axios from 'axios'
import { login, getUserInfo } from '../api/login.js' //

import { ElConfigProvider } from 'element-plus'


const configProviderProps = {
  locale: undefined,
  namespace: 'el',
  size: undefined,
  zIndex: 2000,

  message: {
    max: 3,
    duration: 3000,
    showClose: false,
    center: false,
  },
  // 移除warnHandler属性
}

const router = useRouter()
const route = useRoute()
const loading = ref(false)

// 添加用户类型选择
const userType = ref('USER') // 'USER' for buyer, 'SELLER' for seller

const form = reactive({
  username: 'admin',
  password: '123456',
  remember: true,
  email:'',
  // 为卖家添加的字段
  loginName: 'happy_pet_store'  // 更新为数据库中存在的值
})

const errors = reactive({
  username: '',
  password: '',
  email:'',
  server: ''
})

const showPassword = ref(false)
const usernameInput = ref(null)

function validate() {
  errors.username = ''
  errors.password = ''
  errors.server = ''

  console.log('[login] validate函数被调用，当前form值:', form)
  
  if (userType.value === 'USER') {
    if (!form.username || form.username.trim().length === 0) {
      errors.username = '请输入用户名或邮箱'
      console.log('[login] 用户名验证失败')
    }
  } else {
    if (!form.loginName || form.loginName.trim().length === 0) {
      errors.username = '请输入登录名'
      console.log('[login] 商家登录名验证失败')
    }
  }
  
  if (!form.password || form.password.length === 0) {
    errors.password = '请输入密码'
    console.log('[login] 密码验证失败')
  }
  
  const isValid = !errors.username && !errors.password
  console.log('[login] validate函数返回:', isValid, 'errors:', errors)
  return isValid
}

function applyToken(token) {
  if (token) {
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
  } else {
    delete axios.defaults.headers.common['Authorization']
  }
}

async function submit() {
  console.log('[login] submit函数被调用！')
  if (!validate()) {
    console.log('[login] 表单验证失败，submit函数返回')
    return
  }
  loading.value = true
  errors.server = ''
  try {
    console.log('[login] 开始登录请求，用户类型:', userType.value)
    
    let resp;
    if (userType.value === 'SELLER') {
      // 商家登录
      resp = await axios.post('/auth/seller/login', {
        loginName: form.loginName,
        password: form.password
      })
    } else {
      // 买家登录
      resp = await axios.post('/auth/login', {
        username: form.username,
        password: form.password
      })
    }
    
    console.log('[login] 登录请求成功，完整响应:', resp)
    console.log('[login] 响应状态:', resp.status)
    console.log('[login] 响应数据:', resp.data)

    const token = resp?.data?.token || resp?.data?.accessToken
    const user = resp?.data?.user || resp?.data?.seller || resp?.data?.profile || null
    const userTypeResponse = resp?.data?.userType || 'USER' // 默认为USER类型
    console.log('[login] 解析到的token ->', token)
    console.log('[login] 解析到的用户信息 ->', user)
    console.log('[login] 用户类型 ->', userTypeResponse)

    if (!token) {
      errors.server = '登录失败：未返回令牌'
      loading.value = false
      return
    }

    // save token
    if (form.remember) {
      localStorage.setItem('auth_token', token)
      console.log('[login] token保存到localStorage，key: auth_token, 值:', token)
    } else {
      sessionStorage.setItem('auth_token', token)
      console.log('[login] token保存到sessionStorage，key: auth_token, 值:', token)
    }
    console.log('[login] localStorage中的token:', localStorage.getItem('auth_token'))
    console.log('[login] sessionStorage中的token:', sessionStorage.getItem('auth_token'))

    // set default axios header
    applyToken(token)
    console.log('[login] axios header已设置，Authorization:', axios.defaults.headers.common['Authorization'])

    // save simple user profile if returned
    if (user) {
      try { 
        localStorage.setItem('auth_user', JSON.stringify(user))
        localStorage.setItem('user_type', userTypeResponse) // 保存用户类型
      } catch (e) { /* ignore */ }
      console.log('[login] 用户信息已保存到localStorage')
    }

    // 根据用户类型跳转到不同页面
    if (userTypeResponse === 'SELLER') {
      console.log('[login] 准备跳转到/seller-home')
      await router.push('/seller-home')
    } else {
      console.log('[login] 准备跳转到/home')
      await router.push('/home')
    }
    console.log('[login] 跳转成功')

  } catch (e) {
    console.error('[login] 登录/跳转失败：', e)
    console.error('[login] 错误响应:', e.response)
    console.error('[login] 错误数据:', e.response?.data)
    errors.server = e?.response?.data?.message || e?.message || '网络或服务器错误'
  } finally {
    loading.value = false
  }
}


onMounted(async () => {
  // focus username
  if (usernameInput.value && usernameInput.value.focus) usernameInput.value.focus()

  const token = localStorage.getItem('auth_token') || sessionStorage.getItem('auth_token')
  if (token) {
    applyToken(token)
    try {
      await getUserInfo()
      // 根据保存的用户类型跳转
      const savedUserType = localStorage.getItem('user_type') || 'USER'
      if (savedUserType === 'SELLER') {
        await router.push('/seller-home')
      } else {
        await router.push('/home')
      }
    } catch (e) {
      console.warn('[auto-login] Token 无效，清除并重新登录：', e)
      localStorage.removeItem('auth_token')
      sessionStorage.removeItem('auth_token')
      localStorage.removeItem('user_type') // 清除用户类型
      localStorage.removeItem('auth_user')
      delete axios.defaults.headers.common['Authorization']
    }
  }
})
</script>

<template>
  <!-- 包裹 ConfigProvider 关闭警告 -->
  <el-config-provider v-bind="configProviderProps">
    <div class="page">
      <div class="card" role="main" aria-labelledby="login-title">
        <h2 id="login-title" class="title">登录</h2>

        <!-- 用户类型选择 -->
        <div style="margin-bottom: 16px;">
          <el-radio-group v-model="userType" size="large">
            <el-radio label="USER" size="large">买家登录</el-radio>
            <el-radio label="SELLER" size="large">商家登录</el-radio>
          </el-radio-group>
        </div>

        <el-form label-position="top">
            <el-form-item label="用户名 / 登录名" :error="errors.username||errors.email">
              <el-input 
                v-if="userType === 'USER'" 
                id="username" 
                v-model="form.username" 
                ref="usernameInput" 
                autocomplete="username" 
                :disabled="loading" 
                placeholder="请输入用户名或邮箱"
              />
              <el-input 
                v-else 
                id="loginName" 
                v-model="form.loginName" 
                ref="usernameInput" 
                autocomplete="username" 
                :disabled="loading" 
                placeholder="请输入登录名"
              />
            </el-form-item>

            <el-form-item label="密码" :error="errors.password">
              <el-input
                  id="password"
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  autocomplete="current-password"
                  :disabled="loading"
                  class="password-input"
              >
                <template #suffix>
                  <el-button @click.stop="showPassword = !showPassword" size="small" class="password-toggle-btn">
                  {{ showPassword ? '隐藏' : '显示' }}
                  </el-button>
                </template>
              </el-input>
            </el-form-item>

            <div class="row-between">
              <el-checkbox id="remember" name="remember" v-model="form.remember" :disabled="loading">记住我</el-checkbox>
              <router-link class="link" to="/forgot-password">忘记密码?</router-link>
            </div>

            <div v-if="errors.server" class="error server" role="status">{{ errors.server }}</div>

            <div style="display:flex;gap:8px;flex-direction:column;">
              <el-button type="primary" :loading="loading" native-type="submit" @click="submit">登录</el-button>
              <router-link class="link" to="/register" style="text-align:center;">没有账号？去注册</router-link>
            </div>
          </el-form>
      </div>
    </div>
  </el-config-provider>
</template>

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
  max-width:420px;
  background:#fff;
  border-radius:8px;
  box-shadow:0 6px 18px rgba(0,0,0,0.08);
  padding:24px;
}
.title{
  margin:0 0 16px 0;
  text-align:center;
  font-size:20px;
}
.row-between{
  display:flex;
  justify-content:space-between;
  align-items:center;
  margin:10px 0 16px;
}
.link{
  font-size:13px;
  color:#409eff;
  text-decoration:none;
}
.error{
  color:#f56c6c;
  font-size:13px;
  margin-top:6px;
}
.server{
  margin-bottom:8px;
  text-align:center;
}
@media (max-width:480px){
  .card{ padding:16px; }
}

/* 关键：密码输入框后缀内边距清零 */
.password-input {
  --el-input-suffix-padding: 0 !important;
}

/* 穿透修改Element Plus后缀区域 */
.password-input :deep(.el-input__suffix) {
  padding: 0 !important;          /* 移除后缀区域内边距 */
  margin-right: 0 !important;     /* 移除右侧间距 */
  border-left: none !important;   /* 移除左侧分隔线 */
  height: 100% !important;        /* 高度铺满输入框 */
}

/* 密码切换按钮样式（适配 type="text"） */
.password-toggle-btn {
  padding: 0 12px !important;     /* 自定义按钮内边距 */
  height: 100% !important;        /* 按钮高度铺满输入框 */
  border: none !important;        /* 移除边框 */
  box-shadow: none !important;    /* 移除阴影 */
  color: #606266 !important;      /* 按钮文字颜色 */
  background: transparent !important; /* 确保背景透明 */
}

/* 按钮 hover/focus 状态 */
.password-toggle-btn:hover,
.password-toggle-btn:focus {
  color: #409eff !important; /* hover 时文字变主题色 */
  background: transparent !important;
  border: none !important;
  box-shadow: none !important;
}

/* 禁用状态下按钮样式 */
.password-input :deep(.is-disabled) .password-toggle-btn {
  color: #c0c4cc !important;
  cursor: not-allowed !important;
}
</style>