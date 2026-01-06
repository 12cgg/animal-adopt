<template>
  <div class="my-pets">
    <div class="header">
      <h1>我的宠物</h1>
      <p>管理您发布的宠物信息</p>
    </div>

    <div class="controls">
      <el-button type="primary" @click="goToSubmit">发布新宠物</el-button>
    </div>

    <div class="pets-grid" v-loading="loading">
      <div v-for="pet in pets" :key="pet.id" class="pet-card">
        <div class="pet-image">
          <img :src="pet.images && pet.images.length > 0 ? pet.images[0].url : '/uploads/default-pet.jpg'" :alt="pet.name" />
        </div>
        <div class="pet-info">
          <h3>{{ pet.name }}</h3>
          <p class="pet-type">{{ pet.typeName || '未知类型' }}</p>
          <p class="pet-age">{{ pet.age || '未知' }}岁</p>
          <p class="pet-gender">{{ getGenderText(pet.gender) }}</p>
          <p class="pet-status">
            <el-tag :type="pet.adoptedStatus === 1 ? 'danger' : 'success'">
              {{ pet.adoptedStatus === 1 ? '已领养' : '可领养' }}
            </el-tag>
          </p>
        </div>
        <div class="pet-actions">
          <el-button size="small" @click="viewAdoptionRequests(pet.id)">查看申请</el-button>
          <el-button size="small" type="primary" @click="editPet(pet.id)">编辑</el-button>
          <el-button size="small" type="danger" @click="toggleAdoptionStatus(pet)">下架</el-button>
        </div>
      </div>
    </div>

    <div v-if="pets.length === 0 && !loading" class="empty-state">
      <p>您还没有发布任何宠物</p>
      <el-button type="primary" @click="goToSubmit">立即发布</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const router = useRouter()
const pets = ref([])
const loading = ref(false)

// 获取卖家ID
const getSellerId = () => {
  try {
    const raw = localStorage.getItem('auth_user') || sessionStorage.getItem('auth_user')
    if (raw) {
      const user = JSON.parse(raw)
      return user?.id || user?.userId || null
    }
  } catch (e) {
    console.error('获取卖家ID失败', e)
  }
  return null
}

// 加载宠物列表
const loadPets = async () => {
  loading.value = true
  try {
    const sellerId = getSellerId()
    if (!sellerId) {
      ElMessage.error('请先登录')
      router.push('/login')
      return
    }
    
    const response = await axios.get(`/api/pets/seller/${sellerId}`)
    pets.value = response.data.map(pet => ({
      ...pet,
      images: pet.images || (pet.imageUrl ? [{ url: pet.imageUrl }] : []),
      adoptedStatus: pet.adoptedStatus || pet.adopted_status || 0
    }))
  } catch (error) {
    console.error('加载宠物列表失败:', error)
    ElMessage.error('加载宠物列表失败')
  } finally {
    loading.value = false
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

// 跳转到发布宠物页面
const goToSubmit = () => {
  router.push('/Submit')
}

// 查看领养申请
const viewAdoptionRequests = (petId) => {
  router.push({ name: 'SellerProgress', query: { petId } })
}

// 编辑宠物
const editPet = (petId) => {
  router.push({ name: 'EditPet', params: { id: petId } })
}

// 切换领养状态（下架/上架）
const toggleAdoptionStatus = async (pet) => {
  try {
    await ElMessageBox.confirm(
      `确定要${pet.adoptedStatus === 1 ? '重新上架' : '下架'} ${pet.name} 吗？`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    // 在这里调用API更新宠物状态
    // 例如：await axios.put(`/api/pets/${pet.id}/status`, { adoptedStatus: pet.adoptedStatus === 1 ? 0 : 1 })
    // 为演示目的，暂时只更新本地状态
    pet.adoptedStatus = pet.adoptedStatus === 1 ? 0 : 1
    ElMessage.success('操作成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('更新宠物状态失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

onMounted(() => {
  loadPets()
})
</script>

<style scoped>
.my-pets {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

.header {
  margin-bottom: 24px;
}

.header h1 {
  margin: 0 0 8px 0;
  font-size: 28px;
  color: #2c3e50;
}

.header p {
  margin: 0;
  color: #7f8c8d;
  font-size: 16px;
}

.controls {
  margin-bottom: 24px;
  text-align: right;
}

.pets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
}

.pet-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  overflow: hidden;
  background: white;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  transition: transform 0.2s, box-shadow 0.2s;
}

.pet-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 16px rgba(0,0,0,0.15);
}

.pet-image {
  height: 200px;
  overflow: hidden;
}

.pet-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pet-info {
  padding: 16px;
}

.pet-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #2c3e50;
}

.pet-type, .pet-age, .pet-gender {
  margin: 4px 0;
  font-size: 14px;
  color: #7f8c8d;
}

.pet-status {
  margin: 8px 0;
}

.pet-actions {
  padding: 0 16px 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #95a5a6;
}

.empty-state p {
  margin-bottom: 20px;
  font-size: 18px;
}
</style>