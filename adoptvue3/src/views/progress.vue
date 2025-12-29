<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Clock, Check, Close, Warning } from '@element-plus/icons-vue'
import adoptionApi from '../api/adoption.js'

const loading = ref(false)
const requests = ref([])

// 获取用户ID
const getUserId = () => {
  try {
    const raw = localStorage.getItem('auth_user')
    if (raw) {
      const user = JSON.parse(raw)
      return user?.id || user?.userId || null
    }
  } catch (e) {
    console.error('获取用户ID失败', e)
  }
  return null
}

// 加载领养申请列表
const loadRequests = async () => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    return
  }
  
  loading.value = true
  try {
    const data = await adoptionApi.getByUser(userId)
    requests.value = Array.isArray(data) ? data : []
  } catch (e) {
    console.error('加载领养申请失败:', e)
    ElMessage.error('加载领养申请失败')
    requests.value = []
  } finally {
    loading.value = false
  }
}

// 状态映射
const statusMap = {
  'PENDING': { text: '待审核', type: 'warning', icon: Clock },
  'APPROVED': { text: '已通过', type: 'success', icon: Check },
  'REJECTED': { text: '未通过', type: 'danger', icon: Close },
  'CANCELLED': { text: '已取消', type: 'info', icon: Warning }
}

const getStatusInfo = (status) => {
  return statusMap[status] || { text: status || '未知', type: 'info', icon: Clock }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

// 取消申请
const cancelRequest = async (id) => {
  try {
    await adoptionApi.cancel(id)
    ElMessage.success('申请已取消')
    loadRequests()
  } catch (e) {
    console.error('取消申请失败:', e)
    ElMessage.error('取消失败')
  }
}

onMounted(loadRequests)
</script>

<template>
  <div class="progress-page">
    <div class="page-header">
      <h2>领养申请进程</h2>
      <el-button type="primary" @click="loadRequests" :loading="loading">刷新</el-button>
    </div>

    <div v-loading="loading" class="requests-container">
      <div v-if="!loading && requests.length === 0" class="empty-state">
        <p>暂无领养申请记录</p>
        <p class="sub-text">去“动物领养区”浏览可爱的宠物并发起领养申请吧！</p>
      </div>

      <div v-else class="requests-list">
        <div v-for="req in requests" :key="req.id" class="request-card">
          <div class="request-header">
            <div class="request-number">
              <span class="label">申请编号：</span>
              <span class="value">{{ req.requestNumber || req.request_number || '-' }}</span>
            </div>
            <el-tag :type="getStatusInfo(req.status).type" size="large">
              <el-icon><component :is="getStatusInfo(req.status).icon" /></el-icon>
              {{ getStatusInfo(req.status).text }}
            </el-tag>
          </div>

          <div class="request-body">
            <div class="info-row">
              <span class="label">宠物ID：</span>
              <span class="value">{{ req.petId || req.pet_id }}</span>
            </div>
            <div class="info-row">
              <span class="label">住址：</span>
              <span class="value">{{ req.address || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="label">职业：</span>
              <span class="value">{{ req.occupation || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="label">饲养经验：</span>
              <span class="value">{{ req.experience || '-' }}</span>
            </div>
            <div class="info-row">
              <span class="label">提交时间：</span>
              <span class="value">{{ formatDate(req.submissionDate || req.submission_date) }}</span>
            </div>

            <!-- 驳回原因 -->
            <div v-if="req.status === 'REJECTED' && (req.rejectionReason || req.rejection_reason)" class="rejection-reason">
              <el-alert type="error" :closable="false">
                <template #title>
                  <strong>驳回原因：</strong>{{ req.rejectionReason || req.rejection_reason }}
                </template>
              </el-alert>
            </div>
          </div>

          <div class="request-footer" v-if="req.status === 'PENDING'">
            <el-button type="danger" size="small" @click="cancelRequest(req.id)">取消申请</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.progress-page {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 12px;
}

.empty-state p {
  margin: 0;
  color: #666;
  font-size: 16px;
}

.empty-state .sub-text {
  margin-top: 8px;
  color: #999;
  font-size: 14px;
}

.requests-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.request-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.request-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 16px;
}

.request-number .label {
  color: #888;
  font-size: 14px;
}

.request-number .value {
  font-weight: 600;
  color: #333;
  font-size: 16px;
}

.request-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
}

.info-row .label {
  width: 100px;
  color: #888;
  font-size: 14px;
  flex-shrink: 0;
}

.info-row .value {
  color: #333;
  font-size: 14px;
}

.rejection-reason {
  margin-top: 12px;
}

.request-footer {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}
</style>