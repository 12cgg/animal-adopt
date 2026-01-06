<template>
  <div class="personal-center">
<!--    <div class="header">-->
<!--      <h2>个人中心</h2>-->
<!--    </div>-->

    <div class="content">
      <!-- 个人信息卡片 -->
      <div class="card">
        <h3>个人信息</h3>
        <div class="user-avatar-section">
          <div class="avatar-wrapper">
            <img :src="getUserAvatar()" alt="用户头像" class="avatar" />
            <div class="avatar-upload">
              <input type="file" id="avatar-upload" @change="uploadAvatar" accept="image/*" style="display: none;" />
              <el-button size="small" @click="triggerAvatarUpload">上传头像</el-button>
            </div>
          </div>
        </div>
        <div class="user-info">
          <div class="info-item">
            <label>用户名:</label>
            <span>{{ userInfo.username }}</span>
          </div>
          <div class="info-item">
            <label>邮箱:</label>
            <span>{{ userInfo.email || '未设置' }}</span>
            <el-button size="small" @click="showEditEmail = true">修改</el-button>
          </div>
          <div class="info-item">
            <label>电话:</label>
            <span>{{ userInfo.phone || '未设置' }}</span>
            <el-button size="small" @click="showEditPhone = true">修改</el-button>
          </div>
          <div class="info-item">
            <label>地址:</label>
            <span>{{ userInfo.address || '未设置' }}</span>
            <el-button size="small" @click="showEditAddress = true">修改</el-button>
          </div>
          <div class="info-item">
            <label>职业:</label>
            <span>{{ userInfo.occupation || '未设置' }}</span>
            <el-button size="small" @click="showEditOccupation = true">修改</el-button>
          </div>
          <div class="info-item">
            <label>养宠经验:</label>
            <span>{{ userInfo.experience || '未设置' }}</span>
            <el-button size="small" @click="showEditExperience = true">修改</el-button>
          </div>
        </div>

        <el-button type="primary" @click="showEditPassword = true">修改密码</el-button>
      </div>

      <!-- 实名认证 -->
      <div class="card">
        <h3>实名认证</h3>
        <div class="auth-info">
          <p>认证状态:
            <span :class="['status', { 'status-verified': userInfo.verified, 'status-unverified': !userInfo.verified }]">
              {{ userInfo.verified ? '已认证' : '未认证' }}
            </span>
          </p>
          <p v-if="userInfo.verified">认证时间: {{ userInfo.verifiedAt }}</p>
          <el-button v-if="!userInfo.verified" type="primary" @click="showAuthForm = true">立即认证</el-button>
          <el-button v-else type="primary" @click="showAuthForm = true">重新认证</el-button>
        </div>
      </div>

      <!-- 领养申请记录 -->
      <div class="card">
        <h3>领养申请记录</h3>
        <div class="filter-section">
          <el-radio-group v-model="statusFilter" @change="loadAdoptionRequests">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="PENDING">待审核</el-radio-button>
            <el-radio-button label="APPROVED">已通过</el-radio-button>
            <el-radio-button label="REJECTED">未通过</el-radio-button>
            <el-radio-button label="CANCELLED">已取消</el-radio-button>
          </el-radio-group>
        </div>
        <div class="requests-list">
          <div
            v-for="request in adoptionRequests"
            :key="request.id"
            class="request-item"
          >
            <div class="request-header">
              <span class="pet-name">{{ request.petName }}</span>
              <el-tag
                :type="getStatusType(request.status)"
                size="small"
              >
                {{ getStatusText(request.status) }}
              </el-tag>
            </div>
            <div class="request-details">
              <p>申请编号: {{ request.requestNumber }}</p>
              <p>申请时间: {{ formatDate(request.submissionDate) }}</p>
              <p v-if="request.rejectionReason && request.status === 'REJECTED'">驳回原因: {{ request.rejectionReason }}</p>
            </div>
            <div class="request-actions">
              <el-button
                size="small"
                @click="viewRequestDetail(request)"
              >
                查看详情
              </el-button>
              <el-button
                v-if="request.status === 'PENDING'"
                size="small"
                type="danger"
                @click="cancelRequest(request.id)"
              >
                取消申请
              </el-button>
            </div>
          </div>

          <div v-if="adoptionRequests.length === 0" class="empty-state">
            <p>暂无领养申请记录</p>
          </div>
        </div>
      </div>

      <!-- 已领养宠物 -->
      <div class="card">
        <h3>已领养宠物</h3>
        <div class="adopted-pets">
          <div
            v-for="pet in adoptedPets"
            :key="pet.id"
            class="pet-item"
          >
            <div class="pet-header">
              <span class="pet-name">{{ pet.name }}</span>
              <el-tag type="success" size="small">已领养</el-tag>
            </div>
            <div class="pet-details">
              <p>品种: {{ pet.breed }}</p>
              <p>领养时间: {{ formatDate(pet.adoptionDate) }}</p>
            </div>
          </div>

          <div v-if="adoptedPets.length === 0" class="empty-state">
            <p>暂无已领养宠物</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 修改邮箱对话框 -->
    <el-dialog v-model="showEditEmail" title="修改邮箱" width="400px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditEmail = false">取消</el-button>
        <el-button type="primary" @click="updateUserInfo('email')">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改电话对话框 -->
    <el-dialog v-model="showEditPhone" title="修改电话" width="400px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="电话">
          <el-input v-model="editForm.phone" placeholder="请输入电话"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditPhone = false">取消</el-button>
        <el-button type="primary" @click="updateUserInfo('phone')">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改地址对话框 -->
    <el-dialog v-model="showEditAddress" title="修改地址" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="地址">
          <el-input
            v-model="editForm.address"
            type="textarea"
            :rows="3"
            placeholder="请输入地址"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditAddress = false">取消</el-button>
        <el-button type="primary" @click="updateUserInfo('address')">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改职业对话框 -->
    <el-dialog v-model="showEditOccupation" title="修改职业" width="400px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="职业">
          <el-input v-model="editForm.occupation" placeholder="请输入职业"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditOccupation = false">取消</el-button>
        <el-button type="primary" @click="updateUserInfo('occupation')">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改养宠经验对话框 -->
    <el-dialog v-model="showEditExperience" title="修改养宠经验" width="500px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="养宠经验">
          <el-input
            v-model="editForm.experience"
            type="textarea"
            :rows="4"
            placeholder="请输入养宠经验"
          ></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditExperience = false">取消</el-button>
        <el-button type="primary" @click="updateUserInfo('experience')">确定</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showEditPassword" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input v-model="passwordForm.currentPassword" type="password" placeholder="请输入当前密码"></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码"></el-input>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditPassword = false">取消</el-button>
        <el-button type="primary" @click="updatePassword">确定</el-button>
      </template>
    </el-dialog>

    <!-- 实名认证对话框 -->
    <el-dialog v-model="showAuthForm" title="实名认证" width="500px">
      <el-form :model="authForm" :rules="authRules" ref="authFormRef" label-width="100px">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="authForm.realName" placeholder="请输入真实姓名"></el-input>
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="authForm.idCard" placeholder="请输入身份证号"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAuthForm = false">取消</el-button>
        <el-button type="primary" @click="submitAuth">提交认证</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

// helper: read stored token and user
const getStoredToken = () => {
  return localStorage.getItem('auth_token') || sessionStorage.getItem('auth_token') || null
}
const getStoredUser = () => {
  try {
    const raw = localStorage.getItem('auth_user') || sessionStorage.getItem('auth_user')
    if (raw) return JSON.parse(raw)
  } catch (e) {
    console.warn('解析存储的用户信息失败', e)
  }
  return null
}

// ensure axios has Authorization header if token stored
const ensureAuthHeader = () => {
  const token = getStoredToken()
  if (token && !axios.defaults.headers.common['Authorization']) {
    axios.defaults.headers.common['Authorization'] = `Bearer ${token}`
  }
}

// 用户信息
const userInfo = ref({
  id: null,
  username: '',
  email: '',
  phone: '',
  address: '',
  occupation: '',
  experience: '',
  verified: false,
  verifiedAt: null
})

// 领养申请记录
const adoptionRequests = ref([])
const statusFilter = ref('')
const loading = ref(false)

// 已领养宠物
const adoptedPets = ref([])

// 对话框显示状态
const showEditEmail = ref(false)
const showEditPhone = ref(false)
const showEditAddress = ref(false)
const showEditOccupation = ref(false)
const showEditExperience = ref(false)
const showEditPassword = ref(false)
const showAuthForm = ref(false)

// 编辑表单
const editForm = ref({
  userId: null,
  email: '',
  phone: '',
  address: '',
  occupation: '',
  experience: ''
})

// 密码表单
const passwordForm = ref({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 实名认证表单
const authForm = ref({
  realName: '',
  idCard: ''
})

// 表单验证规则
const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const authRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    {
      pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/,
      message: '请输入正确的身份证号',
      trigger: 'blur'
    }
  ]
}

// 获取用户信息
const loadUserInfo = async () => {
  // First try to load from localStorage to avoid 401 when server-side token mapping is lost
  const local = getStoredUser()
  if (local && local.id) {
    userInfo.value = {
      ...userInfo.value,
      ...local,
      verified: local.verified || false,
      verifiedAt: local.verifiedAt || null
    }
    // set edit form userId
    editForm.value.userId = local.id
  }

  ensureAuthHeader()

  try {
    const response = await axios.get('/auth/user')
    if (response.data && response.data.id) {
      userInfo.value = {
        ...userInfo.value,
        ...response.data,
        verified: response.data.verified || false,
        verifiedAt: response.data.verifiedAt || null
      }
      editForm.value.userId = response.data.id
      // persist fresh user info
      try { localStorage.setItem('auth_user', JSON.stringify(response.data)) } catch (e) {}
    } else {
      // if server didn't return full user, keep local copy
      if (!local) ElMessage.error('获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    // Only show message if we have no local data
    if (!local) ElMessage.error('获取用户信息失败')
  }
}

// 获取领养申请记录
const loadAdoptionRequests = async () => {
  try {
    console.log('加载领养申请记录，状态筛选:', statusFilter.value)
    const params = {}
    if (statusFilter.value) params.status = statusFilter.value

    // Prefer local stored user to avoid repeated /auth/user calls
    let userId = userInfo.value.id
    if (!userId) {
      ensureAuthHeader()
      try {
        const userResponse = await axios.get('/auth/user')
        userId = userResponse.data.id
      } catch (e) {
        const local = getStoredUser()
        userId = local?.id
      }
    }

    if (!userId) {
      throw new Error('无法获取当前用户ID，请先登录')
    }

    console.log('请求参数:', { userId, params })
    const response = await axios.get(`/api/users/${userId}/adoption-requests`, { params })
    console.log('API响应数据:', response.data)
    adoptionRequests.value = response.data.map(req => ({
      ...req,
      petName: req.pet?.name || `宠物 #${req.petId}`,
      requestNumber: req.requestNumber || `REQ-${req.id}`
    }))
    console.log('处理后数据:', adoptionRequests.value)
  } catch (error) {
    console.error('获取领养申请记录失败:', error)
    ElMessage.error('获取领养申请记录失败')
  }
}

// 获取已领养宠物
const loadAdoptedPets = async () => {
  try {
    let userId = userInfo.value.id
    if (!userId) {
      ensureAuthHeader()
      try {
        const userResponse = await axios.get('/auth/user')
        userId = userResponse.data.id
      } catch (e) {
        const local = getStoredUser()
        userId = local?.id
      }
    }

    if (!userId) {
      throw new Error('无法获取当前用户ID，请先登录')
    }

    // 通过查询状态为APPROVED的领养申请来获取已领养的宠物
    const params = { status: 'APPROVED' }
    const response = await axios.get(`/api/users/${userId}/adoption-requests`, { params })
    
    // 将approved的领养申请转换为已领养宠物格式
    adoptedPets.value = response.data.map(req => ({
      id: req.petId,
      name: req.pet?.name || `宠物 #${req.petId}`,
      breed: req.pet?.breed || '未知品种',
      adoptionDate: req.updatedAt || req.submissionDate // 使用更新时间或提交时间作为领养时间
    }))
  } catch (error) {
    console.error('获取已领养宠物失败:', error)
    adoptedPets.value = []
  }
}

// 更新用户信息
const updateUserInfo = async (field) => {
  try {
    const updateData = { [field]: editForm.value[field] }
    await axios.put(`/api/users/${userInfo.value.id}`, updateData)
    ElMessage.success('信息更新成功')

    // 更新本地用户信息
    userInfo.value[field] = editForm.value[field]

    // 关闭对话框
    switch(field) {
      case 'email':
        showEditEmail.value = false
        break
      case 'phone':
        showEditPhone.value = false
        break
      case 'address':
        showEditAddress.value = false
        break
      case 'occupation':
        showEditOccupation.value = false
        break
      case 'experience':
        showEditExperience.value = false
        break
    }

    // 重置表单
    editForm.value[field] = ''
  } catch (error) {
    console.error('更新信息失败:', error)
    ElMessage.error('更新信息失败')
  }
}

// 更新密码
const updatePassword = async () => {
  try {
    await axios.post('/auth/change-password', passwordForm.value)
    ElMessage.success('密码修改成功')
    showEditPassword.value = false
    // 重置表单
    passwordForm.value = {
      currentPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改密码失败')
  }
}

// 提交实名认证
const submitAuth = async () => {
  try {
    // NOTE: backend endpoint is /auth/user-verification
    await axios.post('/auth/user-verification', authForm.value)
    ElMessage.success('认证提交成功，请等待审核')
    showAuthForm.value = false
    // 重置表单
    authForm.value = {
      realName: '',
      idCard: ''
    }
    // 重新加载用户信息
    await loadUserInfo()
  } catch (error) {
    console.error('提交认证失败:', error)
    ElMessage.error('提交认证失败')
  }
}

// 取消申请
const cancelRequest = async (requestId) => {
  try {
    await ElMessageBox.confirm('确定要取消这个领养申请吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await axios.put(`/api/adoption-requests/${requestId}/cancel`)
    ElMessage.success('申请已取消')
    // 重新加载申请记录
    await loadAdoptionRequests()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消申请失败:', error)
      ElMessage.error('取消申请失败')
    }
  }
}

// 查看申请详情
const viewRequestDetail = (request) => {
  // 这里可以跳转到详情页面或显示详情对话框
  ElMessageBox.alert(`
    申请编号: ${request.requestNumber}
    宠物名称: ${request.petName}
    申请状态: ${getStatusText(request.status)}
    申请时间: ${formatDate(request.submissionDate)}
    ${request.rejectionReason ? '驳回原因: ' + request.rejectionReason : ''}
  `, '申请详情', {
    confirmButtonText: '确定'
  })
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态类型
const getStatusType = (status) => {
  switch(status) {
    case 'PENDING': return 'warning'
    case 'APPROVED': return 'success'
    case 'REJECTED': return 'danger'
    case 'CANCELLED': return 'info'
    default: return 'info'
  }
}

// 获取状态文本
const getStatusText = (status) => {
  switch(status) {
    case 'PENDING': return '待审核'
    case 'APPROVED': return '已通过'
    case 'REJECTED': return '未通过'
    case 'CANCELLED': return '已取消'
    default: return status
  }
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

// 触发头像上传
const triggerAvatarUpload = () => {
  document.getElementById('avatar-upload').click()
}

// 上传头像
const uploadAvatar = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // 检查文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }
  
  // 检查文件大小 (限制为2MB)
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过2MB')
    return
  }
  
  try {
    const formData = new FormData()
    formData.append('avatar', file)
    
    const response = await axios.post(`/api/users/${userInfo.value.id}/avatar`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    
    if (response.data && response.data.avatarUrl) {
      // 更新用户信息中的头像URL，添加时间戳防止缓存
      const timestamp = new Date().getTime()
      userInfo.value.profilePic = `${response.data.avatarUrl}?t=${timestamp}`
      ElMessage.success('头像上传成功')
      
      // 更新本地存储的用户信息
      try {
        // 更新localStorage中的用户信息
        const userStr = localStorage.getItem('auth_user')
        if (userStr) {
          const user = JSON.parse(userStr)
          user.profilePic = `${response.data.avatarUrl}?t=${new Date().getTime()}`
          localStorage.setItem('auth_user', JSON.stringify(user))
        }
        
        // 更新sessionStorage中的用户信息
        const sessionUserStr = sessionStorage.getItem('auth_user')
        if (sessionUserStr) {
          const user = JSON.parse(sessionUserStr)
          user.profilePic = `${response.data.avatarUrl}?t=${new Date().getTime()}`
          sessionStorage.setItem('auth_user', JSON.stringify(user))
        }
      } catch (e) {
        console.error('更新本地用户信息失败:', e)
      }
    } else {
      ElMessage.error('头像上传失败')
    }
  } catch (error) {
    console.error('上传头像失败:', error)
    ElMessage.error('头像上传失败')
  }
}

// 页面初始化
onMounted(async () => {
  await loadUserInfo()
  await loadAdoptionRequests()
  await loadAdoptedPets()
})
</script>

<style scoped>
.personal-center {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
  background-color: #f5f5f5;
  min-height: calc(100vh - 48px);
}

.header {
  margin-bottom: 24px;
}

.header h2 {
  margin: 0;
  font-size: 24px;
  color: #333;
}

.content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.card {
  background: white;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.card h3 {
  margin-top: 0;
  margin-bottom: 16px;
  font-size: 18px;
  color: #333;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 12px;
}

.user-info {
  margin-bottom: 20px;
}

.user-avatar-section {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.avatar-wrapper {
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #e0e0e0;
  margin-bottom: 10px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
  padding: 8px 0;
}

.info-item label {
  width: 100px;
  font-weight: 500;
  color: #666;
}

.info-item span {
  flex: 1;
  color: #333;
  margin-right: 12px;
}

.auth-info p {
  margin: 8px 0;
}

.status {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.status-verified {
  background-color: #f0f9ff;
  color: #00a0e9;
  border: 1px solid #00a0e9;
}

.status-unverified {
  background-color: #fef0f0;
  color: #f56c6c;
  border: 1px solid #f56c6c;
}

.filter-section {
  margin-bottom: 16px;
}

.requests-list {
  max-height: 400px;
  overflow-y: auto;
}

.request-item {
  border: 1px solid #f0f0f0;
  border-radius: 6px;
  padding: 16px;
  margin-bottom: 12px;
}

.request-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.pet-name {
  font-weight: 600;
  font-size: 16px;
}

.request-details p {
  margin: 4px 0;
  color: #666;
  font-size: 14px;
}

.request-actions {
  margin-top: 12px;
  text-align: right;
}

.adopted-pets {
  max-height: 400px;
  overflow-y: auto;
}

.pet-item {
  border: 1px solid #f0f0f0;
  border-radius: 6px;
  padding: 16px;
  margin-bottom: 12px;
}

.pet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

@media (max-width: 768px) {
  .personal-center {
    padding: 12px;
  }

  .info-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .info-item label {
    margin-bottom: 4px;
  }

  .request-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>