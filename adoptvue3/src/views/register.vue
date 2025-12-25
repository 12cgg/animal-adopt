<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const showPassword = ref(false)
const usernameInput = ref(null)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  remember: true
})

function validateConfirm(rule, value, callback) {
  if (!value) {
    return callback(new Error('请再次输入密码'))
  }
  if (value !== form.password) {
    return callback(new Error('两次密码不一致'))
  }
  callback()
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '邮箱格式不正确', trigger: ['blur','change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const errors = reactive({ server: '' })
const elFormRef = ref(null)

watch(() => form.password, () => {
  // 当密码变动时，重新校验确认密码
  if (elFormRef.value) {
    elFormRef.value.validateField('confirmPassword')
  }
})

async function handleSubmit() {
  errors.server = ''
  if (!elFormRef.value) return

  // use callback-style validate to avoid unhandled promise rejections
  elFormRef.value.validate(async (valid, fields) => {
    if (!valid) {
      console.log('[register] validation failed', fields)
      // show first field error if available
      const firstKey = Object.keys(fields || {})[0]
      if (firstKey && fields[firstKey] && fields[firstKey].length) {
        errors.server = fields[firstKey][0].message || '表单验证未通过'
      } else {
        errors.server = '表单验证未通过'
      }
      return
    }

    loading.value = true
    try {
      const payload = {
        username: form.username,
        email: form.email,
        password: form.password
      }
      const resp = await axios.post('/auth/register', payload)
      console.log('[register] server response', resp && resp.data)
      ElMessage.success(resp?.data?.message || '注册成功，请登录')
      router.replace('/login')
    } catch (e) {
      console.error('[register] error', e)
      errors.server = e?.response?.data?.message || e?.response?.data?.error || e?.message || '注册失败，请重试'
    } finally {
      loading.value = false
    }
  })
}

onMounted(() => {
  if (usernameInput.value && usernameInput.value.focus) usernameInput.value.focus()
})
</script>

<template>
  <div class="page">
    <div class="card" role="main" aria-labelledby="register-title">
      <h2 id="register-title" class="title">注册</h2>

      <el-form ref="elFormRef" :model="form" :rules="rules" label-position="top">
        <el-form-item prop="username" label="用户名">
          <el-input id="reg-username" v-model="form.username" ref="usernameInput" :disabled="loading" />
        </el-form-item>

        <el-form-item prop="email" label="邮箱">
          <el-input id="reg-email" v-model="form.email" :disabled="loading" />
        </el-form-item>

        <el-form-item prop="password" label="密码">
          <el-input
            id="reg-password"
            v-model="form.password"
            :type="showPassword ? 'text' : 'password'"
            autocomplete="new-password"
            :disabled="loading"
          >
            <template #suffix>
              <el-button @click.stop="showPassword = !showPassword" size="small">{{ showPassword ? '隐藏' : '显示' }}</el-button>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="confirmPassword" label="确认密码">
          <el-input
            id="reg-confirm"
            v-model="form.confirmPassword"
            :type="showPassword ? 'text' : 'password'"
            autocomplete="new-password"
            :disabled="loading"
          />
        </el-form-item>

        <div class="row-between">
          <el-checkbox v-model="form.remember" :disabled="loading">记住我</el-checkbox>
          <router-link class="link" to="/login">已有账号？去登录</router-link>
        </div>

        <div v-if="errors.server" class="error server">{{ errors.server }}</div>

        <div style="margin-top:12px; display:flex; gap:8px; flex-direction:column">
          <el-button type="primary" :loading="loading" @click="handleSubmit">注册</el-button>
        </div>
      </el-form>
    </div>
  </div>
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
</style>