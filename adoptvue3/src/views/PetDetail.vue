<template>
  <div class="pet-detail-page" v-loading="loading">
    <div class="container" v-if="pet">
      <!-- 顶部面包屑 -->
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>宠物详情</el-breadcrumb-item>
        <el-breadcrumb-item>{{ pet.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <div class="detail-card">
        <el-row :gutter="40">
          <!-- 左侧：轮播图 -->
          <el-col :xs="24" :md="12">
            <el-carousel trigger="click" height="400px" class="pet-carousel">
              <el-carousel-item v-for="(img, index) in petImages" :key="index">
                <el-image :src="img" fit="cover" class="carousel-image" :preview-src-list="petImages" :initial-index="index" />
              </el-carousel-item>
              <el-carousel-item v-if="petImages.length === 0">
                <div class="no-image">暂无图片</div>
              </el-carousel-item>
            </el-carousel>
          </el-col>

          <!-- 右侧：基础信息与操作 -->
          <el-col :xs="24" :md="12">
            <h1 class="pet-name">
              {{ pet.name }}
              <el-tag :type="pet.gender === '公' ? 'primary' : 'danger'" effect="dark" size="small" class="gender-tag">
                {{ pet.gender }}
              </el-tag>
            </h1>

            <div class="pet-meta">
              <div class="meta-item">
                <span class="label">品种：</span>
                <span class="value">{{ pet.breed || '未知' }}</span>
              </div>
              <div class="meta-item">
                <span class="label">年龄：</span>
                <span class="value">{{ pet.age }} 岁</span>
              </div>
              <div class="meta-item">
                <span class="label">状态：</span>
                <el-tag :type="statusType(pet.status)">{{ pet.status }}</el-tag>
              </div>
            </div>

            <div class="action-buttons">
              <el-button type="primary" size="large" icon="ChatDotRound" @click="handleConsult">
                咨询送养人
              </el-button>
              <el-button type="success" size="large" icon="DocumentChecked" @click="handleAdopt" :disabled="pet.status !== '待领养'">
                申请领养
              </el-button>
            </div>
          </el-col>
        </el-row>

        <el-divider />

        <!-- 详情内容 Tabs -->
        <el-tabs v-model="activeTab" class="detail-tabs">
          <el-tab-pane label="详细信息" name="info">
            <div class="info-section">
              <h3>性格描述</h3>
              <p>{{ pet.personality || '暂无描述' }}</p>

              <h3>健康状况</h3>
              <p>{{ pet.healthStatus || '暂无描述' }}</p>

              <h3>领养要求</h3>
              <p>{{ pet.adoptionRequirements || '暂无特殊要求' }}</p>
            </div>
          </el-tab-pane>

          <el-tab-pane label="健康报告" name="health">
             <div class="health-report">
                <h3>疫苗/驱虫记录</h3>
                <div v-if="pet.vaccinationRecord">
                   <p>{{ pet.vaccinationRecord }}</p>
                </div>
                <div v-else class="empty-text">暂无记录</div>
             </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-empty v-else description="未找到宠物信息" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getPet } from '../api/pet.js'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const petId = route.params.id
const loading = ref(false)
const pet = ref(null)
const activeTab = ref('info')

// 模拟图片数据，实际应从 pet.images 获取
const petImages = computed(() => {
  if (pet.value && pet.value.images && pet.value.images.length > 0) {
    return pet.value.images
  }
  // 如果没有图片，返回默认图或空数组
  return pet.value?.imageUrl ? [pet.value.imageUrl] : []
})

const statusType = (status) => {
  const map = {
    '待领养': 'success',
    '已领养': 'info',
    '申请中': 'warning'
  }
  return map[status] || 'info'
}

const fetchPet = async () => {
  loading.value = true
  try {
    const res = await getPet(petId)
    const data = res.data || res
    // Backend returns { pet: {...}, images: [...], vaccinationRecords: [...] }
    if (data && data.pet) {
      const p = data.pet
      pet.value = {
        ...p,
        status: formatStatus(p.adoptedStatus),
        gender: formatGender(p.gender),
        personality: p.personalityDescription,
        // Map images from data.images list
        images: data.images ? data.images.map(img => img.url) : [],
        vaccinationRecord: data.vaccinationRecords ? data.vaccinationRecords.map(v => `${v.vaccineName} (${v.dateAdministered})`).join(', ') : ''
      }
    } else {
      pet.value = data // Fallback
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('获取宠物详情失败')
  } finally {
    loading.value = false
  }
}

const handleConsult = () => {
  // 跳转到聊天页面，传递 sellerId
  if (!pet.value) return
  // pet.value.seller is the Seller object from backend
  const targetId = pet.value.seller?.id
  if (targetId) {
    router.push({ path: '/conversation', query: { targetId: targetId } })
  } else {
    ElMessage.warning('无法获取送养人信息')
  }
}

const handleAdopt = () => {
  router.push({ name: 'AdoptionForm', params: { petId: petId } })
}

const formatStatus = (status) => {
  if (status === 0) return '待领养'
  if (status === 1) return '已领养'
  if (status === 2) return '申请中'
  return status
}

const formatGender = (gender) => {
  if (gender === 'M') return '公'
  if (gender === 'F') return '母'
  return '未知'
}

onMounted(() => {
  if (petId) {
    fetchPet()
  }
})
</script>

<style scoped>
.pet-detail-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.detail-card {
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.pet-carousel {
  border-radius: 8px;
  overflow: hidden;
  background-color: #f5f7fa;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #909399;
  font-size: 14px;
}

.pet-name {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 28px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 10px;
}

.gender-tag {
  vertical-align: middle;
}

.pet-meta {
  margin-bottom: 25px;
}

.meta-item {
  margin-bottom: 12px;
  font-size: 16px;
}

.meta-item .label {
  color: #909399;
  width: 60px;
  display: inline-block;
}

.meta-item .value {
  color: #303133;
  font-weight: 500;
}

.price-section {
  margin-bottom: 30px;
  font-size: 20px;
}

.price-section .label {
  color: #909399;
  font-size: 16px;
}

.price-section .price {
  color: #f56c6c;
  font-weight: bold;
  font-size: 24px;
}

.free-price {
  color: #67c23a;
  font-weight: bold;
  font-size: 24px;
}

.action-buttons {
  display: flex;
  gap: 15px;
  margin-top: 20px;
}

.detail-tabs {
  margin-top: 30px;
}

.info-section h3 {
  font-size: 18px;
  color: #303133;
  margin: 20px 0 10px;
  border-left: 4px solid #409eff;
  padding-left: 10px;
}

.info-section p {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 15px;
}

.empty-text {
  color: #909399;
  font-style: italic;
}

@media (max-width: 768px) {
  .pet-carousel {
    height: 250px;
    margin-bottom: 20px;
  }

  .pet-name {
    font-size: 24px;
  }
}
</style>
