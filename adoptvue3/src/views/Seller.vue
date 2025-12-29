<template>
  <div class="seller-page">
    <el-card class="search-card">
      <div style="display:flex;gap:8px;align-items:center">
        <el-input v-model="q" placeholder="搜索流浪社区/卖家" @keyup.enter="search" clearable />
        <el-button type="primary" @click="search">搜索</el-button>
      </div>
    </el-card>

    <div class="seller-list" v-loading="loading">
      <div v-if="!loading && sellers.length === 0" class="empty-state">
        <p>暂无商家</p>
      </div>
      <div v-else class="seller-rows">
        <div v-for="s in sellers" :key="s.id" class="seller-row" @click="go(s.id)">
          <div class="seller-avatar">
            <img :src="s.avatar || 'https://via.placeholder.com/60'" alt="avatar" />
          </div>
          <div class="seller-info">
            <h3>{{ s.name }}</h3>
            <p class="seller-location"><el-icon><Location /></el-icon> {{ s.location || '未知地址' }}</p>
          </div>
          <div class="seller-stats">
            <div class="stat-item">
              <el-icon color="#f7ba2a"><Star /></el-icon>
              <span class="stat-value">{{ s.avg_rating ? s.avg_rating.toFixed(1) : '暂无' }}</span>
              <span class="stat-label">评分</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ s.review_count || 0 }}</span>
              <span class="stat-label">评价</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ s.pet_count || 0 }}</span>
              <span class="stat-label">宠物</span>
            </div>
          </div>
          <div class="seller-contact">
            <el-icon><Phone /></el-icon> {{ s.contact_info || '暂无联系方式' }}
          </div>
          <div class="seller-actions">
            <el-button type="primary" size="small" @click.stop="go(s.id)">查看评价</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Star, Phone } from '@element-plus/icons-vue'
import sellerApi from '../api/seller.js'
import { ElMessage } from 'element-plus'

const q = ref('')
const sellers = ref([])
const loading = ref(false)
const router = useRouter()

async function loadList() {
  loading.value = true
  try {
    const res = await sellerApi.list(q.value)
    sellers.value = Array.isArray(res) ? res : []
  } catch (e) {
    console.error('load sellers error', e)
    ElMessage.error('加载商家失败')
    sellers.value = []
  } finally {
    loading.value = false
  }
}

function search() { loadList() }
function go(id) { router.push({ name: 'SellerProfile', params: { id } }) }

onMounted(loadList)
</script>

<style scoped>
.seller-page {
  padding: 20px;
  background-color: #f5f5f5;
  min-height: 100vh;
}

.search-card {
  margin-bottom: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.seller-rows {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.seller-row {
  display: flex;
  align-items: center;
  background: white;
  border-radius: 8px;
  padding: 16px 20px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: all 0.2s;
}

.seller-row:hover {
  background-color: #fafafa;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.seller-avatar img {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  object-fit: cover;
}

.seller-info {
  flex: 1;
  margin-left: 16px;
  min-width: 150px;
}

.seller-info h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.seller-location {
  margin: 0;
  color: #888;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.seller-stats {
  display: flex;
  gap: 24px;
  margin: 0 30px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 14px;
}

.stat-value {
  font-weight: 600;
  color: #333;
  margin-right: 2px;
}

.stat-label {
  color: #999;
  font-size: 12px;
}

.seller-contact {
  color: #666;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
  min-width: 180px;
}

.seller-actions {
  margin-left: 20px;
}

@media (max-width: 768px) {
  .seller-row {
    flex-wrap: wrap;
    gap: 12px;
  }

  .seller-stats {
    margin: 0;
    width: 100%;
    justify-content: space-around;
  }

  .seller-contact {
    width: 100%;
  }

  .seller-actions {
    margin-left: 0;
    width: 100%;
  }

  .seller-actions .el-button {
    width: 100%;
  }
}
</style>