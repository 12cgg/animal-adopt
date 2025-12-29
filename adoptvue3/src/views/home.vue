<template>
  <div class="home-container">
    <!-- 头部搜索区域 -->
    <div class="search-section">
      <div class="search-card">
        <!-- 分类标签 -->
        <div class="category-tabs">
          <button
              @click="selectedType = 'all'"
              :class="['category-btn', { active: selectedType === 'all' }]"
          >
            全部
          </button>
          <button
              v-for="type in petTypes"
              :key="type.id"
              @click="selectedType = type.id"
              :class="['category-btn', { active: selectedType === type.id }]"
          >
            {{ type.name }}
          </button>
        </div>

        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
              v-model="searchQuery"
              placeholder="搜索宠物名字或品种..."
              prefix-icon="Search"
              size="large"
          />
        </div>
      </div>
    </div>

    <!-- 宠物卡片展示区 -->
    <div class="pets-section" v-loading="loading">
        <div v-if="filteredPets.length === 0 && !loading" class="empty-state">
          <p>暂无符合条件的宠物</p>
        </div>
        <div v-else class="pets-grid">
          <div
              v-for="pet in filteredPets"
              :key="pet.id"
              class="pet-card"
              @click="handlePetClick(pet)"
          >
            <!-- 宠物图片 -->
            <div class="pet-image">
              <img :src="pet.images[0]?.url || 'https://via.placeholder.com/400'" :alt="pet.name" />
              <div class="pet-type-badge">{{ pet.typeName }}</div>
            </div>

            <!-- 宠物信息 -->
            <div class="pet-info">
              <div class="pet-header">
                <h3>{{ pet.name }}</h3>
                <span class="pet-age">{{ pet.age }}岁</span>
              </div>

              <div class="pet-details">
                <p>品种: {{ pet.breed }}</p>
                <p>性别: {{ getGenderText(pet.gender) }}</p>
                <p class="pet-description">{{ pet.personality_description }}</p>
              </div>

              <!-- 操作按钮 -->
              <div class="pet-actions">
                <el-button
                    type="primary"
                    @click.stop="handlePetClick(pet)"
                >
                  <el-icon><Promotion /></el-icon>
                  领养
                </el-button>
                <el-button
                    @click.stop="handleConsult(pet.id, pet.seller_id)"
                >
                  <el-icon><ChatDotRound /></el-icon>
                  咨询
                </el-button>
              </div>
            </div>
          </div>
        </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog
        v-model="showDetail"
        :title="selectedPet?.name"
        width="800px"
        @close="selectedPet = null"
    >
      <div v-if="selectedPet" class="pet-detail">
        <!-- 宠物图片 -->
        <div class="detail-image">
          <img :src="selectedPet.images[0]?.url || 'https://via.placeholder.com/800'" :alt="selectedPet.name" />
        </div>

        <!-- 基本信息 -->
        <div class="detail-info-grid">
          <div class="info-item">
            <span class="label">品种</span>
            <span class="value">{{ selectedPet.breed }}</span>
          </div>
          <div class="info-item">
            <span class="label">年龄</span>
            <span class="value">{{ selectedPet.age }}岁</span>
          </div>
          <div class="info-item">
            <span class="label">性别</span>
            <span class="value">{{ getGenderText(selectedPet.gender) }}</span>
          </div>
          <div class="info-item">
            <span class="label">类型</span>
            <span class="value">{{ selectedPet.typeName }}</span>
          </div>
        </div>

        <!-- 健康状况 -->
        <div class="detail-section">
          <h3>
            <el-icon><Document /></el-icon>
            健康状况
          </h3>
          <p class="section-content">{{ selectedPet.health_status }}</p>
        </div>

        <!-- 疫苗记录 -->
        <div v-if="selectedPet.vaccinations && selectedPet.vaccinations.length > 0" class="detail-section">
          <h3>
            <el-icon><Calendar /></el-icon>
            疫苗记录
          </h3>
          <div class="vaccination-list">
            <div v-for="(vac, idx) in selectedPet.vaccinations" :key="idx" class="vaccination-item">
              <span class="vac-name">{{ vac.vaccineName || vac.vaccine_name }}</span>
              <span class="vac-date">{{ vac.dateAdministered || vac.date_administered }}</span>
            </div>
          </div>
        </div>

        <!-- 性格描述 -->
        <div class="detail-section">
          <h3>性格描述</h3>
          <p class="section-content">{{ selectedPet.personality_description }}</p>
        </div>

        <!-- 领养要求 -->
        <div class="detail-section">
          <h3>领养要求</h3>
          <p class="section-content">{{ selectedPet.adoption_requirements }}</p>
        </div>

        <!-- 卖家信息 -->
        <div class="detail-section">
          <h3>
            <el-icon><User /></el-icon>
            卖家信息
          </h3>
          <div class="seller-info-card">
            <p><strong>卖家名称：</strong>{{ selectedPet.sellerName }}</p>
            <p><strong>联系方式：</strong>{{ selectedPet.sellerContact }}</p>
            <p><strong>地址：</strong>{{ selectedPet.sellerLocation }}</p>
            <el-button type="primary" size="small" @click="handleSellerClick(selectedPet.seller_id)" style="margin-top: 12px;">
              查看卖家详情与评价
            </el-button>
          </div>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" size="large" @click="handleAdopt(selectedPet.id)">
            <el-icon><Promotion /></el-icon>
            申请领养
          </el-button>
          <el-button size="large" @click="handleConsult(selectedPet.id, selectedPet.seller_id)">
            <el-icon><ChatDotRound /></el-icon>
            咨询卖家
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Promotion, ChatDotRound, Document, Calendar, User } from '@element-plus/icons-vue'
import axios from 'axios'
import { getPet } from '../api/pet.js'

const router = useRouter()

// 状态管理
const pets = ref([])
const petTypes = ref([])
const selectedType = ref('all')
const searchQuery = ref('')
const selectedPet = ref(null)
const showDetail = ref(false)
const loading = ref(true)

// 获取用户ID的函数
const getCurrentUserId = async () => {
  try {
    // 首先尝试从本地存储获取
    let userId = null
    const localUserRaw = localStorage.getItem('auth_user')
    if (localUserRaw) {
      try {
        const localUser = JSON.parse(localUserRaw)
        userId = localUser?.id || localUser?.userId || localUser?.user?.id || null
      } catch (e) {
        // 解析失败，忽略错误
      }
    }

    // 如果本地存储中没有用户ID，从服务器获取
    if (!userId) {
      const resp = await axios.get('/auth/user')
      userId = resp?.data?.id || resp?.data?.user?.id || resp?.data?.userId || resp?.data?.profile?.id || null
    }

    return userId
  } catch (error) {
    console.error('获取用户信息失败:', error)
    return null
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchPetTypes()
  fetchPets()
})

// 获取宠物类型
const fetchPetTypes = async () => {
  try {
    const response = await axios.get('/api/pet-types')
    petTypes.value = response.data
  } catch (error) {
    ElMessage.error('获取宠物类型失败')
    console.error('获取宠物类型失败:', error)
  }
}

// 获取宠物列表
const fetchPets = async () => {
  loading.value = true
  try {
    const response = await axios.get('/api/pets', {
      params: { adoptedStatus: 0 }
    })
    pets.value = response.data.map(p => ({
      id: p.id,
      name: p.name || p.petName || p.pet_name || '暂无名称',
      type_id: (p.type && typeof p.type.id !== 'undefined') ? p.type.id : (p.typeId || p.type_id || null),
      typeName: (p.type && p.type.name) ? p.type.name : (p.typeName || p.type_name || (p.typeId ? String(p.typeId) : '未知')),
      age: (typeof p.age !== 'undefined' && p.age !== null) ? p.age : '',
      gender: typeof p.gender === 'string' ? p.gender : (p.gender?.name || (p.isMale ? 'M' : (p.isFemale ? 'F' : 'U'))),
      breed: p.breed || p.breedName || p.breed_name || '未知',
      health_status: p.healthStatus || p.health_status || p.health || p.description || '暂无信息',
      personality_description: p.personality_description || p.personalityDescription || p.personality || p.description || '暂无信息',
      adoption_requirements: p.adoption_requirements || p.adoptionRequirements || p.requirements || '暂无信息',
      adopted_status: (typeof p.isAdopted !== 'undefined') ? (p.isAdopted ? 1 : 0) : (typeof p.adopted_status !== 'undefined' ? p.adopted_status : 0),
      seller_id: (p.seller && typeof p.seller.id !== 'undefined') ? p.seller.id : (p.sellerId || p.seller_id || null),
      sellerName: p.sellerName || p.seller_name || (typeof p.seller === 'object' ? p.seller.name : (p.seller || '暂无信息')),
      sellerContact: p.sellerContact || p.seller_contact || (typeof p.seller === 'object' ? p.seller.contactInfo : null) || '暂无联系方式',
      sellerLocation: p.sellerLocation || p.seller_location || (typeof p.seller === 'object' ? p.seller.location : null) || '暂无地址',
      images: (p.images && p.images.length) ? p.images : (p.imageUrl ? [{ url: p.imageUrl, is_primary: true }] : []),
      vaccinations: p.vaccinationRecords || p.vaccinations || p.vaccineRecords || []
    }))
  } catch (error) {
    ElMessage.error('获取宠物列表失败')
    console.error('获取宠物列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 过滤宠物
const filteredPets = computed(() => {
  return pets.value.filter(pet => {
    const matchesType = selectedType.value === 'all' || pet.type_id === selectedType.value
    const matchesSearch = pet.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
        pet.breed.toLowerCase().includes(searchQuery.value.toLowerCase())
    return matchesType && matchesSearch
  })
})

// 处理宠物卡片点击
const handlePetClick = async (pet) => {
  try {
    const details = await getPet(pet.id)
    // 合并列表数据和详情数据
    selectedPet.value = {
      ...pet,
      images: details.images || [],
      vaccinations: details.vaccinationRecords || []
    }
    showDetail.value = true
  } catch (error) {
    ElMessage.error('获取宠物详情失败')
    console.error('获取宠物详情失败:', error)
  }
}

// 处理领养申请
const handleAdopt = async (petId) => {
  try {
    const userId = await getCurrentUserId()
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    const response = await axios.post('/api/adoption-requests', {
      pet_id: petId,
      user_id: userId,
    })
    
    ElMessage.success(`已提交 ${selectedPet.value.name} 的领养申请！请在"领养申请进程"中查看状态。`)
    showDetail.value = false
  } catch (error) {
    console.error('提交领养申请失败:', error)
    ElMessage.error(error.response?.data?.message || '提交领养申请失败')
  }
}

// 处理咨询
const handleConsult = async (petId, sellerId) => {
  try {
    const userId = await getCurrentUserId()
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    
    // 这里假设有一个创建咨询会话的API端点
    // 实际API可能需要根据具体实现调整
    const response = await axios.post('/api/conversations', {
      pet_id: petId,
      seller_id: sellerId,
      user_id: userId,
    })
    
    ElMessage.success(`已创建与卖家的咨询会话！请前往“聊天室”查看。`)
    showDetail.value = false
  } catch (error) {
    console.error('创建咨询会话失败:', error)
    ElMessage.error(error.response?.data?.message || '创建咨询会话失败')
  }
}

// 跳转到卖家详情页
const handleSellerClick = (sellerId) => {
  if (!sellerId) {
    ElMessage.warning('卖家信息不完整')
    return
  }
  showDetail.value = false
  router.push({ name: 'SellerProfile', params: { id: sellerId } })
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
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
  padding: 24px;
}

/* 搜索区域 */
.search-section {
  max-width: 1400px;
  margin: 0 auto 32px;
}

.search-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 24px;
}

.category-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
}

.category-btn {
  padding: 8px 20px;
  border-radius: 20px;
  border: none;
  background-color: #f0f0f0;
  color: #666;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.category-btn:hover {
  background-color: #e0e0e0;
}

.category-btn.active {
  background-color: #409eff;
  color: white;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.3);
}

/* 宠物展示区 */
.pets-section {
  max-width: 1400px;
  margin: 0 auto;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
  font-size: 16px;
}

.pets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
}

.pet-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.pet-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.12);
}

.pet-image {
  position: relative;
  height: 240px;
  background-color: #f0f0f0;
}

.pet-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pet-type-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: white;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.pet-info {
  padding: 20px;
}

.pet-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.pet-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.pet-age {
  font-size: 14px;
  color: #999;
}

.pet-details {
  font-size: 14px;
  color: #666;
  margin-bottom: 16px;
}

.pet-details p {
  margin: 6px 0;
}

.pet-description {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pet-actions {
  display: flex;
  gap: 8px;
}

.pet-actions .el-button {
  flex: 1;
}

/* 详情弹窗 */
.pet-detail {
  max-height: 70vh;
  overflow-y: auto;
}

.detail-image {
  margin-bottom: 24px;
  border-radius: 8px;
  overflow: hidden;
}

.detail-image img {
  width: 100%;
  height: 400px;
  object-fit: cover;
}

.detail-info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.info-item {
  background-color: #f7f8fa;
  padding: 16px;
  border-radius: 8px;
}

.info-item .label {
  display: block;
  font-size: 13px;
  color: #999;
  margin-bottom: 4px;
}

.info-item .value {
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.detail-section {
  margin-bottom: 24px;
}

.detail-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-content {
  background-color: #f7f8fa;
  padding: 16px;
  border-radius: 8px;
  color: #666;
  line-height: 1.6;
  margin: 0;
}

.vaccination-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.vaccination-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #f7f8fa;
  padding: 12px 16px;
  border-radius: 8px;
}

.vac-name {
  font-weight: 500;
  color: #333;
}

.vac-date {
  font-size: 13px;
  color: #999;
}

.dialog-footer {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.dialog-footer .el-button {
  flex: 1;
  max-width: 200px;
}

.seller-info-card {
  background-color: #f7f8fa;
  padding: 16px;
  border-radius: 8px;
}

.seller-info-card p {
  margin: 8px 0;
  color: #666;
  line-height: 1.6;
}

.seller-info-card strong {
  color: #333;
}

/* 响应式 */
@media (max-width: 768px) {
  .pets-grid {
    grid-template-columns: 1fr;
  }

  .detail-info-grid {
    grid-template-columns: 1fr;
  }
}
</style>