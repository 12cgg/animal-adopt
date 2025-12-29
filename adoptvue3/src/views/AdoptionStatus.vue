<template>
  <div class="status-page" v-if="loaded">
    <el-card>
      <h3>申请编号：{{ data.requestNumber || data.request_number }}</h3>
      <el-tag :type="tagType">{{ data.status }}</el-tag>
      <p>提交时间：{{ data.createdAt || data.submissionDate || data.submission_date || '-' }}</p>

      <div v-if="data.rejectionReason" style="margin-top:12px;">
        <h4>驳回原因</h4>
        <el-alert type="warning" :title="data.rejectionReason" />
      </div>

      <div v-if="photos.length" style="margin-top:12px;">
        <h4>附件</h4>
        <div class="attachments">
          <a v-for="(u, i) in photos" :key="i" :href="u.url || u" target="_blank">
            <img :src="u.url || u" alt="att" />
          </a>
        </div>
      </div>

      <div style="margin-top:16px;">
        <el-button @click="refresh">刷新</el-button>
        <el-button v-if="canCancel" type="danger" @click="cancel">取消申请</el-button>
      </div>
    </el-card>
  </div>
  <div v-else>
    <el-skeleton rows="4" />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import adoptionApi from '../api/adoption.js'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id || route.query.id || 0)
const data = ref({})
const loaded = ref(false)
const photos = ref([])
let pollTimer = null

const tagType = computed(() => data.value.status === 'APPROVED' ? 'success' : (data.value.status === 'REJECTED' ? 'danger' : 'info'))
const statusText = computed(() => data.value.status || data.value.status)
const canCancel = computed(() => data.value.status === 'PENDING' || data.value.status === 'REVIEWING')

async function fetchOnce() {
  try {
    if (!id) throw new Error('missing id')
    const res = await adoptionApi.getById(id)
    data.value = res || {}
    photos.value = res.envPhotos || res.attachmentUrls || []
    loaded.value = true
    if (res.status === 'APPROVED' || res.status === 'REJECTED') stopPoll()
  } catch (e) {
    // fallback: try localStorage last_adoption_request
    try {
      const raw = localStorage.getItem('last_adoption_request')
      if (raw) {
        const saved = JSON.parse(raw)
        if (saved && (saved.id === id || String(saved.requestNumber || saved.request_number) === String(route.params.id || route.query.id))) {
          data.value = saved
          photos.value = saved.envPhotos || saved.attachmentUrls || []
          loaded.value = true
          return
        }
      }
    } catch (ex) {}
    ElMessage.error('获取申请信息失败，或该申请不存在')
    loaded.value = false
  }
}

function startPoll() {
  stopPoll()
  pollTimer = window.setInterval(() => {
    fetchOnce()
  }, 8000)
}

function stopPoll() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

async function refresh() { await fetchOnce() }

async function cancel() {
  try {
    // if this is the locally saved sample/last request, handle locally
    const savedRaw = localStorage.getItem('last_adoption_request')
    if (savedRaw) {
      try {
        const saved = JSON.parse(savedRaw)
        if (saved && (saved.id === id || String(saved.requestNumber || saved.request_number) === String(route.params.id || route.query.id))) {
          saved.status = 'CANCELLED'
          localStorage.setItem('last_adoption_request', JSON.stringify(saved))
          data.value = saved
          ElMessage.success('本地保存的申请已取消（仅本地模拟）')
          return
        }
      } catch (ex) {}
    }
    // otherwise call backend cancel
    const updated = await adoptionApi.cancelApplication(id)
    data.value = updated
    photos.value = updated.envPhotos || updated.attachmentUrls || []
    ElMessage.success('取消成功')
  } catch (e) {
    ElMessage.error('取消失败：' + (e?.response?.data || e?.message || ''))
  }
}

onMounted(() => {
  if (!id) { ElMessage.error('未找到申请 id'); router.push('/home'); return }
  fetchOnce()
  startPoll()
})

onUnmounted(() => stopPoll())
</script>

<style scoped>
.attachments { display:flex; gap:8px; margin-top:8px; flex-wrap:wrap }
.attachments img { width:120px; height:80px; object-fit:cover; border-radius:6px; border:1px solid #eee }
</style>
