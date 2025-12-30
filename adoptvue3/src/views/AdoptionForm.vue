<template>
  <div class="adoption-form-page">
    <el-card class="form-card">
      <h2>提交领养申请</h2>
      <el-form :model="form" ref="formRef" label-width="100px">
        <el-form-item label="住址" prop="address" :rules="[{ required: true, message: '请填写住址', trigger: 'blur' }]">
          <el-input v-model="form.address" placeholder="填写详细住址"></el-input>
        </el-form-item>

        <el-form-item label="职业">
          <el-input v-model="form.occupation" placeholder="可选"></el-input>
        </el-form-item>

        <el-form-item label="饲养经验">
          <el-input type="textarea" v-model="form.experience" placeholder="可选"></el-input>
        </el-form-item>

        <el-form-item label="居住环境图片">
          <input type="file" multiple accept="image/*" @change="onFiles" />
          <div class="thumbs">
            <div v-for="(p, idx) in previews" :key="idx" class="thumb">
              <img :src="p" alt="居住环境图片预览" />
              <button @click="removePreview(idx)">x</button>
            </div>
          </div>
        </el-form-item>

        <el-form-item>
          <el-progress v-if="uploading" :percentage="progress" />
          <el-button type="primary" :loading="submitting" @click="submit">提交申请</el-button>
          <el-button @click="cancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import adoptionApi from '../api/adoption.js'
import { getUserInfo } from '../api/login.js'

const route = useRoute()
const router = useRouter()
const petId = Number(route.params.petId || route.query.petId || 0)

const formRef = ref(null)
const form = reactive({ petId, address: '', occupation: '', experience: '' })
const files = ref([])
const previews = ref([])
const submitting = ref(false)
const uploading = ref(false)
const progress = ref(0)

// limits (align with server settings in application.yml)
const PER_FILE_LIMIT = 20 * 1024 * 1024 // 20MB per file
const TOTAL_REQUEST_LIMIT = 50 * 1024 * 1024 // 50MB total

onMounted(() => {
  if (!petId) {
    ElMessage.error('未指定要领养的宠物');
    router.back()
  }
})

function totalFilesSize(additional = []) {
  let total = 0
  files.value.forEach(f => total += f.size)
  additional.forEach(f => total += f.size)
  return total
}

function onFiles(e) {
  const input = e.target
  if (!input.files) return
  const incoming = Array.from(input.files)
  // check per-file size first
  for (const f of incoming) {
    if (!f.type.startsWith('image/')) { ElMessage.warning('仅支持图片'); return }
    if (f.size > PER_FILE_LIMIT) { ElMessage.warning(`单张图片不得超过 ${Math.round(PER_FILE_LIMIT/1024/1024)}MB`); return }
  }
  // check total size including existing files
  const incomingSize = incoming.reduce((s, f) => s + f.size, 0)
  if (totalFilesSize(incoming) > TOTAL_REQUEST_LIMIT) {
    ElMessage.warning(`图片总大小不得超过 ${Math.round(TOTAL_REQUEST_LIMIT/1024/1024)}MB`)
    return
  }

  incoming.forEach(f => {
    files.value.push(f)
    const reader = new FileReader()
    reader.onload = () => previews.value.push(String(reader.result))
    reader.readAsDataURL(f)
  })
  // reset input to allow re-selecting same file(s)
  try { input.value = '' } catch (err) { /* ignore when not supported */ }
}

function removePreview(idx) {
  previews.value.splice(idx, 1)
  files.value.splice(idx, 1)
}

async function submit() {
  if (!form.address || form.address.trim() === '')
  { ElMessage.error('住址为必填'); return }
  try {
    // ensure logged in and attach userId if backend requires it
    // quick check: if no auth token, force user to login to avoid 401 from backend
    const token = localStorage.getItem('auth_token') || sessionStorage.getItem('auth_token')
    if (!token) {
      ElMessage.warning('请先登录');
      return router.push({ path: '/login' })
    }

    // try to get userId from local cache first (saved at login), fallback to backend call
    let userId = null
    try {
      const localUserRaw = localStorage.getItem('auth_user')
      if (localUserRaw) {
        try { const lu = JSON.parse(localUserRaw); userId = lu?.id || lu?.userId || lu?.id }
        catch (e) { /* ignore parse error */ }
      }
      if (!userId) {
        const resp = await getUserInfo()
        // adapt to different backend shapes
        userId = resp?.data?.id || resp?.data?.user?.id || resp?.data?.userId || resp?.data?.profile?.id || null
      }
    } catch (e) {
      // failed to obtain user info from server — force login
      ElMessage.warning('请先登录');
      return router.push({ path: '/login' })
    }

    if (!userId) {
      ElMessage.warning('无法获取用户身份信息，请重新登录');
      return router.push({ path: '/login' })
    }

    // final size checks before submitting
    if (files.value.some(f => f.size > PER_FILE_LIMIT)) {
      ElMessage.error(`存在超过单文件大小限制的图片（${Math.round(PER_FILE_LIMIT/1024/1024)}MB）`)
      return
    }
    if (totalFilesSize() > TOTAL_REQUEST_LIMIT) {
      ElMessage.error(`图片总大小超过限制（${Math.round(TOTAL_REQUEST_LIMIT/1024/1024)}MB）`)
      return
    }

    submitting.value = true
    uploading.value = files.value.length > 0
    progress.value = 0

    const payload = {
      petId: form.petId,
      userId,
      address: form.address,
      occupation: form.occupation,
      experience: form.experience,
      files: files.value
    }

    const res = await adoptionApi.submitAdoption(payload, (evt) => {
      if (evt && evt.lengthComputable) {
        progress.value = Math.round((evt.loaded / evt.total) * 100)
      }
    })

    ElMessage.success('提交成功，申请编号：' + (res.requestNumber || res.request_number || ''))
    // persist a copy locally so user can see it after refresh if backend list is empty
    try {
      localStorage.setItem('last_adoption_request', JSON.stringify(res))
    } catch (e) {
      console.warn('failed to store last_adoption_request', e)
    }
    // backend returns saved object with id
    const reqId = res.id || res.ID || res.id
    if (reqId) {
      router.push({ name: 'AdoptionStatus', params: { id: reqId } })
    } else {
      router.push({ path: '/' })
    }
  } catch (e) {
    console.error('adoption submit error', e)
    let errorMessage = '提交失败'
    
    if (e.code === 'ECONNABORTED' || e.message.includes('timeout')) {
      errorMessage = '请求超时，请稍后重试'
    } else if (e.response?.status === 413) {
      errorMessage = '请求数据过大，请减少上传图片数量或压缩图片后重试'
    } else if (e.response?.status === 400) {
      errorMessage = '请求数据格式错误，请检查输入信息'
    } else if (e.response?.status === 500) {
      errorMessage = '服务器内部错误，请稍后重试'
    } else {
      const serverMsg = e?.response?.data || e?.message || '提交失败'
      errorMessage = '提交失败：' + (typeof serverMsg === 'string' ? serverMsg : JSON.stringify(serverMsg))
    }
    
    ElMessage.error(errorMessage)
  } finally {
    submitting.value = false
    uploading.value = false
    progress.value = 0
  }
}

function cancel() { router.back() }
</script>

<style scoped>
.form-card { max-width: 800px; margin: 24px auto; padding: 20px }
.thumbs { display:flex; gap:8px; margin-top:8px; flex-wrap:wrap }
.thumb { position:relative; width:80px; height:80px; overflow:hidden; border:1px solid #eee; border-radius:6px }
.thumb img { width:100%; height:100%; object-fit:cover }
.thumb button { position:absolute; top:2px; right:2px; background:rgba(0,0,0,0.5); color:#fff; border:none; border-radius:50%; width:20px; height:20px; cursor:pointer }
</style>
