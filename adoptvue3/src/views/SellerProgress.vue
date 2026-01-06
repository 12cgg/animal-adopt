<template>
  <div class="seller-progress">
    <h1>领养申请处理</h1>
    <p>管理用户的领养申请，审核并处理宠物领养状态</p>
    
    <el-card class="filter-card">
      <el-form :inline="true" :model="filters">
        <el-form-item label="申请状态">
          <el-select v-model="filters.status" placeholder="请选择状态" clearable style="width: 200px;">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadAdoptionRequests">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="requests-list">
      <el-card 
        v-for="request in adoptionRequests" 
        :key="request.id" 
        class="request-card"
        :class="{ 'expanded': expandedRequest === request.id }"
      >
        <div class="request-header" @click="toggleExpand(request.id)">
          <div class="request-info">
            <h3>{{ request.petName }} - {{ request.requestNumber }}</h3>
            <p>申请人：{{ request.userName }} | 申请时间：{{ request.submissionDate }}</p>
            <el-tag 
              :type="getStatusType(request.status)" 
              size="small"
              style="margin-left: 10px;"
            >
              {{ getStatusText(request.status) }}
            </el-tag>
          </div>
          <i 
            class="expand-icon" 
            :class="expandedRequest === request.id ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"
          />
        </div>
        
        <div v-show="expandedRequest === request.id" class="request-details">
          <div class="user-info">
            <h4>申请人信息</h4>
            <p><strong>姓名：</strong>{{ request.userName }}</p>
            <p><strong>邮箱：</strong>{{ request.userEmail }}</p>
            <p><strong>电话：</strong>{{ request.userPhone || '未提供' }}</p>
            <p><strong>职业：</strong>{{ request.userOccupation }}</p>
            <p><strong>经验：</strong>{{ request.userExperience }}</p>
          </div>
          
          <div class="pet-info">
            <h4>申请宠物</h4>
            <p><strong>名称：</strong>{{ request.petName }}</p>
            <p><strong>类型：</strong>{{ request.petType }}</p>
            <p><strong>年龄：</strong>{{ request.petAge }}岁</p>
            <p><strong>性别：</strong>{{ getGenderText(request.petGender) }}</p>
            <p><strong>品种：</strong>{{ request.petBreed || '未提供' }}</p>
          </div>
          
          <div class="adoption-info">
            <h4>领养信息</h4>
            <p><strong>居住地址：</strong>{{ request.address }}</p>
          </div>
          
          <div class="environment-photos">
            <h4>居住环境照片</h4>
            <div class="photo-grid">
              <div 
                v-for="(photo, index) in request.environmentPhotos" 
                :key="index" 
                class="photo-item"
              >
                <el-image 
                  :src="photo.url" 
                  :preview-src-list="request.environmentPhotos.map(p => p.url)"
                  :initial-index="index"
                  fit="cover"
                  class="photo"
                />
                <p class="photo-desc">{{ photo.description || `环境照片 ${index + 1}` }}</p>
              </div>
            </div>
          </div>
          
          <div class="actions" v-if="request.status === 'PENDING'">
            <el-button type="success" @click="approveRequest(request)">批准申请</el-button>
            <el-button type="danger" @click="rejectRequest(request)">拒绝申请</el-button>
          </div>
          
          <div v-if="request.rejectionReason" class="rejection-reason">
            <h4>拒绝原因</h4>
            <p>{{ request.rejectionReason }}</p>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 拒绝申请对话框 -->
    <el-dialog v-model="showRejectDialog" title="拒绝申请" width="500px">
      <el-form :model="rejectForm">
        <el-form-item label="拒绝原因">
          <el-input 
            v-model="rejectForm.reason" 
            type="textarea" 
            :rows="4"
            placeholder="请输入拒绝原因"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRejectDialog = false">取消</el-button>
        <el-button type="primary" @click="confirmReject">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// 数据
const adoptionRequests = ref([])
const expandedRequest = ref(null)
const showRejectDialog = ref(false)
const rejectForm = ref({
  requestId: null,
  reason: ''
})

const filters = ref({
  status: ''
})

// 获取领养申请数据
const loadAdoptionRequests = async () => {
  try {
    // 从后端API获取卖家相关的领养申请数据
    const params = {}
    if (filters.value.status) {
      params.status = filters.value.status
    }
    const response = await axios.get('/api/seller/adoption-requests', { params })
    adoptionRequests.value = response.data.map(request => ({
      id: request.id,
      requestNumber: request.requestNumber,
      petId: request.petId,
      userId: request.userId,
      userName: '未知用户', // 需要通过API获取用户信息
      userEmail: '未知邮箱', // 需要通过API获取用户信息
      userPhone: '未知电话', // 需要通过API获取用户信息
      userOccupation: request.occupation || '未知职业',
      userExperience: request.experience || '未知经验',
      address: request.address || '未知地址',
      status: request.status,
      submissionDate: request.submissionDate || '未知日期',
      rejectionReason: request.rejectionReason || '',
      environmentPhotos: [] // 需要单独获取环境照片
    }))

    // 并行获取所有申请相关的用户信息和宠物信息
    const requests = adoptionRequests.value
    for (let i = 0; i < requests.length; i++) {
      const request = requests[i]
      
      // 获取用户信息
      try {
        const userResponse = await axios.get(`/api/users/${request.userId}`)
        if (userResponse.data) {
          request.userName = userResponse.data.name || userResponse.data.username || '未知用户'
          request.userEmail = userResponse.data.email || '未知邮箱'
          request.userPhone = userResponse.data.phone || '未知电话'
        }
      } catch (err) {
        console.error(`获取用户信息失败 (ID: ${request.userId}):`, err)
      }
      
      // 获取宠物信息
      try {
        const petResponse = await axios.get(`/api/pets/${request.petId}`)
        if (petResponse.data) {
          request.petName = petResponse.data.name || '未知宠物'
          request.petType = petResponse.data.type?.name || '未知类型'
          request.petAge = petResponse.data.age || 0
          request.petGender = petResponse.data.gender || 'U'
          request.petBreed = petResponse.data.breed || ''
        }
      } catch (err) {
        console.error(`获取宠物信息失败 (ID: ${request.petId}):`, err)
        request.petName = '未知宠物'
      }
      
      // 获取环境照片
      try {
        const photosResponse = await axios.get(`/api/adoption-requests/${request.id}/photos`)
        if (photosResponse.data && Array.isArray(photosResponse.data)) {
          request.environmentPhotos = photosResponse.data
        }
      } catch (err) {
        console.warn(`获取环境照片失败 (ID: ${request.id}):`, err)
        request.environmentPhotos = []
      }
    }
  } catch (error) {
    console.error('加载领养申请失败:', error)
    adoptionRequests.value = []
    ElMessage.error('加载领养申请失败')
  }
}

// 切换展开状态
const toggleExpand = (requestId) => {
  expandedRequest.value = expandedRequest.value === requestId ? null : requestId
}

// 获取状态类型
const getStatusType = (status) => {
  switch (status) {
    case 'PENDING': return 'warning'
    case 'APPROVED': return 'success'
    case 'REJECTED': return 'danger'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch (status) {
    case 'PENDING': return '待审核'
    case 'APPROVED': return '已通过'
    case 'REJECTED': return '已拒绝'
    case 'CANCELLED': return '已取消'
    default: return status
  }
}

// 获取性别文本
const getGenderText = (gender) => {
  const genderMap = {
    'M': '公',
    'F': '母',
    'U': '未知'
  }
  return genderMap[gender] || '未知'
}

// 批准申请
const approveRequest = async (request) => {
  try {
    await ElMessageBox.confirm(
      `确定要批准 ${request.petName} 的领养申请吗？批准后该宠物将下架。`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 调用后端API批准申请
    const response = await axios.put(`/api/seller/adoption-requests/${request.id}/status`, null, {
      params: { status: 'APPROVED' }
    })
    
    // 更新本地数据
    const req = adoptionRequests.value.find(r => r.id === request.id)
    if (req) {
      req.status = 'APPROVED'
    }
    
    ElMessage.success(`${request.petName} 已批准领养，宠物已下架`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批准申请失败:', error)
      ElMessage.error('批准申请失败')
    }
  }
}

// 拒绝申请
const rejectRequest = (request) => {
  rejectForm.value = {
    requestId: request.id,
    reason: ''
  }
  showRejectDialog.value = true
}

// 确认拒绝
const confirmReject = async () => {
  if (!rejectForm.value.reason.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  try {
    // 调用后端API拒绝申请
    const response = await axios.put(`/api/seller/adoption-requests/${rejectForm.value.requestId}/status`, null, {
      params: { 
        status: 'REJECTED',
        reason: rejectForm.value.reason
      }
    })
    
    // 更新本地数据
    const req = adoptionRequests.value.find(r => r.id === rejectForm.value.requestId)
    if (req) {
      req.status = 'REJECTED'
      req.rejectionReason = rejectForm.value.reason
    }
    
    showRejectDialog.value = false
    ElMessage.success('申请已拒绝')
  } catch (error) {
    console.error('拒绝申请失败:', error)
    ElMessage.error('拒绝申请失败')
  }
}

onMounted(() => {
  loadAdoptionRequests()
})

</script>

<style scoped>
.seller-progress {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 20px;
  padding: 20px;
}

.requests-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.request-card {
  margin-bottom: 10px;
}

.request-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.request-header:hover {
  background-color: #ebedf2;
}

.request-info h3 {
  margin: 0 0 5px 0;
  color: #303133;
}

.request-info p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.expand-icon {
  font-size: 18px;
  transition: transform 0.3s;
}

.request-details {
  padding: 20px;
  border-top: 1px solid #ebeef5;
  margin-top: 10px;
}

.user-info, .pet-info, .adoption-info, .environment-photos {
  margin-bottom: 20px;
}

.user-info h4, .pet-info h4, .adoption-info h4, .environment-photos h4 {
  margin: 0 0 15px 0;
  color: #303133;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 5px;
}

.user-info p, .pet-info p, .adoption-info p {
  margin: 8px 0;
  color: #606266;
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
}

.photo-item {
  text-align: center;
}

.photo {
  width: 100%;
  height: 150px;
  border-radius: 4px;
  cursor: pointer;
}

.photo-desc {
  margin: 5px 0 0 0;
  font-size: 12px;
  color: #909399;
}

.actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.rejection-reason {
  margin-top: 20px;
  padding: 15px;
  background-color: #fef0f0;
  border-radius: 4px;
  border-left: 4px solid #f56c6c;
}

.rejection-reason h4 {
  margin: 0 0 10px 0;
  color: #f56c6c;
}

.rejection-reason p {
  margin: 0;
  color: #f56c6c;
}
</style>