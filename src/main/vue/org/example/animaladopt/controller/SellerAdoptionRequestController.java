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

    // 获取每个申请相关的用户信息和宠物信息
    for (let i = 0; i < adoptionRequests.value.length; i++) {
      const request = adoptionRequests.value[i]
      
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