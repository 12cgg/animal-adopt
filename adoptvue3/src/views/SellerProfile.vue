<template>
  <div class="seller-profile">
    <el-card class="header-card">
      <div style="display:flex;align-items:center;gap:12px">
        <img :src="seller.avatar || '/uploads/avatars/1.png'" alt="seller avatar" style="width:72px;height:72px;border-radius:6px;object-fit:cover" />
        <div>
          <h2 style="margin:0">{{ seller.name || ('商家 ' + sellerId) }}</h2>
          <div style="color:#666;font-size:13px">{{ seller.intro || '' }}</div>
        </div>
      </div>
      <div style="margin-top:8px">平均评分：<strong>{{ (average || 0).toFixed(1) }}</strong> / 5</div>
    </el-card>

    <el-row gutter="20" style="margin-top:16px">
      <el-col :span="10">
        <el-card>
          <h3>提交评价</h3>
          <el-form :model="form">
            <el-form-item label="健康评分">
              <el-rate v-model="form.healthRating" :max="5" />
            </el-form-item>
            <el-form-item label="流程评分">
              <el-rate v-model="form.processRating" :max="5" />
            </el-form-item>
            <el-form-item label="服务评分">
              <el-rate v-model="form.serviceRating" :max="5" />
            </el-form-item>
            <el-form-item label="评论">
              <el-input type="textarea" v-model="form.comment" rows="4" />
            </el-form-item>
            <el-form-item label="上传图片（示例）">
              <input type="file" multiple @change="onFiles" />
              <div v-if="previews.length" style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap">
                <img v-for="(p,idx) in previews" :key="idx" :src="p" :alt="`preview-${idx}`" style="width:96px;height:72px;object-fit:cover;border-radius:6px" />
              </div>
            </el-form-item>
            <el-button type="primary" @click="submit" :loading="submitting">提交评价</el-button>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="14">
        <el-card>
          <h3>用户评价</h3>
          <div v-if="items.length===0">暂无评价</div>
          <div v-for="ev in items" :key="ev.id" style="border-bottom:1px solid #f5f5f5;padding:12px 0">
            <div style="display:flex;justify-content:space-between;align-items:center">
              <div>
                <div style="font-weight:600">评分： 健康 {{ ev.healthRating }} · 流程 {{ ev.processRating }} · 服务 {{ ev.serviceRating }}</div>
                <div style="color:#999;font-size:12px">发布于: {{ ev.dateSubmitted || ev.createTime || ev.date_submitted }}</div>
              </div>
              <div>
                <el-button type="text" @click="like(ev.id)">点赞 ({{ ev.likeCount || 0 }})</el-button>
              </div>
            </div>
            <div style="margin-top:8px">{{ ev.comment }}</div>
            <div v-if="ev.mediaUrls" style="margin-top:8px;display:flex;gap:8px;flex-wrap:wrap">
              <template v-for="(u, i) in normalizeMedia(ev.mediaUrls)" :key="i">
                <img :src="u" :alt="`media-${i}`" style="width:120px;height:90px;object-fit:cover;border-radius:6px" />
              </template>
            </div>
            <!-- replies -->
            <div style="margin-top:10px;padding-left:8px;border-left:2px solid #f0f0f0">
              <div v-if="(repliesMap[ev.id] || []).length === 0" style="color:#888">暂无回复</div>
              <div v-for="r in repliesMap[ev.id] || []" :key="r.id" style="margin-top:8px">
                <div style="font-size:13px;color:#333"><strong>用户#{{ r.user_id }}</strong> <span style="color:#999;margin-left:8px">{{ r.date_submitted }}</span></div>
                <div style="color:#444;margin-top:4px">{{ r.content }}</div>
              </div>
              <div style="margin-top:8px;display:flex;gap:8px;align-items:center">
                <el-input v-model="replyInputs[ev.id]" placeholder="写回复..." size="small" style="flex:1" />
                <el-button size="small" type="primary" @click="postReply(ev.id)">回复</el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRoute } from 'vue-router'
import sellerApi from '../api/seller.js'
import evaluationApi from '../api/evaluation.js'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const route = useRoute()
const sellerId = Number(route.params.id)
const seller = ref({})
const average = ref(0)
const items = ref([])

const form = ref({
  petId: null,
  userId: null,
  healthRating: 5,
  processRating: 5,
  serviceRating: 5,
  comment: '',
  mediaUrls: []
})
const previews = ref([])
const selectedFiles = ref([]) // hold File objects to upload
const repliesMap = reactive({}) // replies per evaluation id
const replyInputs = reactive({})

async function load() {
  // prefill petId from route query if present
  try {
    const qpid = route.query.petId || route.query.pet_id || route.query.pet || null
    if (qpid) {
      const num = Number(qpid)
      if (!isNaN(num)) form.value.petId = num
    }
  } catch (e) { /* ignore */ }

  // load seller info from seller list endpoint as simple approach
  try {
    // 直接从后端获取特定卖家信息，而不是从列表中查找
    const response = await axios.get(`/api/sellers/${sellerId}`)
    seller.value = response.data
  } catch (e) {
    // 如果上面的方法失败，使用卖家列表作为备用方案
    try {
      const list = await sellerApi.list('')
      const s = list.find(x => Number(x.id) === Number(sellerId))
      seller.value = s || { id: sellerId, name: '商家 ' + sellerId }
    } catch (err) {
      seller.value = { id: sellerId, name: '商家 ' + sellerId }
    }
  }

  try {
    const res = await evaluationApi.listBySeller(sellerId)
    average.value = res.average || 0
    items.value = res.items || []
  } catch (e) {
    items.value = []
  }
  // fetch replies for each evaluation
  for (const ev of items.value) {
    try {
      const r = await evaluationApi.getReplies(ev.id)
      repliesMap[ev.id] = r || []
    } catch (e) {
      repliesMap[ev.id] = []
    }
    replyInputs[ev.id] = ''
  }
}

function onFiles(e) {
  const f = Array.from(e.target.files || [])
  // show previews locally; in real app upload files to server first
  previews.value = []
  selectedFiles.value = []
  f.forEach(file => {
    const reader = new FileReader()
    reader.onload = () => previews.value.push(reader.result)
    reader.readAsDataURL(file)
    selectedFiles.value.push(file)
  })
}

function normalizeMedia(media) {
  if (!media) return []
  try {
    if (typeof media === 'string' && media.startsWith('[')) {
      return JSON.parse(media)
    }
  } catch (e) {}
  if (Array.isArray(media)) return media
  if (typeof media === 'string') return media.split(',').map(s => s.trim()).filter(Boolean)
  return []
}

async function submit() {
  // basic validation: comments or ratings
  submitting.value = true
  try {
    // attach userId if available
    try {
      const raw = localStorage.getItem('auth_user')
      if (raw) {
        const u = JSON.parse(raw)
        form.value.userId = u?.id || u?.userId || null
      }
    } catch (e) {}

    // upload media first if any files selected
    let mediaUrls = []
    if (selectedFiles.value && selectedFiles.value.length > 0) {
      try {
        mediaUrls = await evaluationApi.uploadMedia(selectedFiles.value)
      } catch (e) {
        console.error('upload failed', e)
        ElMessage.error('媒体上传失败')
        submitting.value = false
        return
      }
    }
    // send payload
    const payload = {
      petId: form.value.petId,
      userId: form.value.userId,
      comment: form.value.comment,
      healthRating: form.value.healthRating,
      processRating: form.value.processRating,
      serviceRating: form.value.serviceRating,
      mediaUrls: JSON.stringify(mediaUrls)
    }
    await evaluationApi.post(sellerId, payload)
    ElMessage.success('评价提交成功')
    form.value.comment = ''
    previews.value = []
    selectedFiles.value = []
    await load()
  } catch (e) {
    console.error(e)
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

async function postReply(evaluationId) {
  const content = (replyInputs[evaluationId] || '').trim()
  if (!content) { ElMessage.warning('回复不能为空'); return }
  let userId = null
  try { const raw = localStorage.getItem('auth_user'); if (raw) userId = JSON.parse(raw)?.id } catch (e) {}
  if (!userId) { ElMessage.warning('请先登录后再回复'); return }
  try {
    await evaluationApi.postReply(evaluationId, { userId, content })
    // reload replies
    const r = await evaluationApi.getReplies(evaluationId)
    repliesMap[evaluationId] = r || []
    replyInputs[evaluationId] = ''
  } catch (e) {
    ElMessage.error('回复失败')
  }
}

async function like(id) {
  try {
    await evaluationApi.like(id)
    await load()
  } catch (e) {
    ElMessage.error('点赞失败')
  }
}

onMounted(load)
</script>

<style scoped>
.seller-profile { padding: 16px }
.header-card { padding: 12px }
</style>
