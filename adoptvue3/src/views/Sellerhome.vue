<template>
  <div class="seller-home">
    <div class="sidebar-container">
      <SellSidebar />
    </div>
    <div class="main-content">
      <div class="content-header">
        <h1>商家中心</h1>
        <p>管理您的宠物和领养申请</p>
      </div>

      <div class="dashboard-content">
        <!-- 统计卡片 -->
        <div class="stats-grid">
          <router-link to="/MyPets" class="stat-card-link">
            <div class="stat-card">
              <div class="stat-icon pets">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="8" r="3"/>
                  <path d="M12 14c-4 0-7 2-7 5v1h14v-1c0-3-3-5-7-5z"/>
                </svg>
              </div>
              <div class="stat-details">
                <div class="stat-label">我的宠物</div>
                <div class="stat-value">{{ petCount }}</div>
              </div>
            </div>
          </router-link>

          <div class="stat-card">
            <div class="stat-icon applications">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <path d="M14 2v6h6M16 13H8M16 17H8M10 9H8"/>
              </svg>
            </div>
            <div class="stat-details">
              <div class="stat-label">待处理申请</div>
              <div class="stat-value">{{ pendingApplications }}</div>
            </div>
          </div>

          <div class="stat-card">
            <div class="stat-icon messages">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
              </svg>
            </div>
            <div class="stat-details">
              <div class="stat-label">未读消息</div>
              <div class="stat-value">{{ unreadMessages }}</div>
            </div>
          </div>

          <router-link to="/seller-evaluations" class="stat-card-link">
            <div class="stat-card">
              <div class="stat-icon rating">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                </svg>
              </div>
              <div class="stat-details">
                <div class="stat-label">平均评分</div>
                <div class="stat-value">{{ averageRating }}</div>
              </div>
            </div>
          </router-link>
        </div>

        <!-- 最近活动 -->
        <div class="activity-grid">
          <div class="activity-card">
            <div class="activity-header">
              <h3>最新领养申请</h3>
              <button class="view-all-btn">查看全部 →</button>
            </div>
            <div class="activity-content">
              <div v-if="recentApplications.length > 0" class="activity-list">
                <div v-for="app in recentApplications" :key="app.id" class="activity-item">
                  <div class="item-main">
                    <div class="item-title">{{ app.petName }}</div>
                    <div class="item-subtitle">{{ app.applicantName }}</div>
                  </div>
                  <div class="item-side">
                    <span class="status-badge" :class="getStatusClass(app.status)">
                      {{ app.status }}
                    </span>
                    <div class="item-date">{{ app.date }}</div>
                  </div>
                </div>
              </div>
              <div v-else class="empty-state">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                  <path d="M14 2v6h6"/>
                </svg>
                <p>暂无领养申请</p>
              </div>
            </div>
          </div>

          <div class="activity-card">
            <div class="activity-header">
              <h3>最近消息</h3>
              <button class="view-all-btn">查看全部 →</button>
            </div>
            <div class="activity-content">
              <div v-if="recentMessages.length > 0" class="activity-list">
                <div v-for="msg in recentMessages" :key="msg.id" class="activity-item">
                  <div class="item-main">
                    <div class="item-title">{{ msg.sender }}</div>
                    <div class="item-subtitle">{{ msg.content }}</div>
                  </div>
                  <div class="item-side">
                    <div class="item-date">{{ msg.date }}</div>
                  </div>
                </div>
              </div>
              <div v-else class="empty-state">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                </svg>
                <p>暂无消息</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import SellSidebar from '../components/SellSidebar.vue'
import axios from 'axios'

const petCount = ref(0)
const pendingApplications = ref(0)
const unreadMessages = ref(0)
const averageRating = ref('0.0')

const recentApplications = ref([])
const recentMessages = ref([])

onMounted(() => {
  loadSellerData()
})

function getStatusClass(status) {
  const map = {
    '待审核': 'pending',
    '已通过': 'approved',
    '已拒绝': 'rejected',
    '已取消': 'cancelled'
  }
  return map[status] || 'pending'
}

async function loadSellerData() {
  try {
    const response = await axios.get('/api/seller/dashboard')
    const data = response.data

    petCount.value = data.petCount || 0
    pendingApplications.value = data.pendingApplications || 0
    unreadMessages.value = data.unreadMessages || 0
    averageRating.value = data.averageRating ? parseFloat(data.averageRating).toFixed(1) : '0.0'

    const recentReqs = data.recentApplications || []
    recentApplications.value = []

    for (const req of recentReqs) {
      try {
        const petResponse = await axios.get(`/api/pets/${req.petId}`)
        const petName = petResponse.data.name || '未知宠物'

        const userResponse = await axios.get(`/api/users/${req.userId}`)
        const userName = userResponse.data.name || userResponse.data.username || '未知用户'

        recentApplications.value.push({
          id: req.id,
          petName: petName,
          applicantName: userName,
          status: req.status === 'PENDING' ? '待审核' :
              req.status === 'APPROVED' ? '已通过' :
                  req.status === 'REJECTED' ? '已拒绝' : '已取消',
          date: req.submissionDate ? new Date(req.submissionDate).toLocaleDateString() : '未知日期'
        })
      } catch (err) {
        console.error('获取申请详情失败:', err)
      }
    }

    if (data.recentMessages) {
      recentMessages.value = data.recentMessages
    }

  } catch (error) {
    console.error('加载卖家数据失败:', error)
  }
}
</script>

<style scoped>
.seller-home {
  display: flex;
  min-height: 100vh;
  background: #f8f9fa;
}

.sidebar-container {
  flex-shrink: 0;
}

.main-content {
  flex: 1;
  padding: 32px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

.content-header {
  margin-bottom: 32px;
}

.content-header h1 {
  margin: 0 0 6px 0;
  font-size: 28px;
  font-weight: 600;
  color: #2c3e50;
  letter-spacing: -0.5px;
}

.content-header p {
  margin: 0;
  color: #6c757d;
  font-size: 15px;
}

.dashboard-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 20px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
  border: 1px solid #e9ecef;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon.pets {
  background: #e7f3ff;
  color: #1a73e8;
}

.stat-icon.applications {
  background: #fef3e7;
  color: #f59e0b;
}

.stat-icon.messages {
  background: #e7f9f5;
  color: #10b981;
}

.stat-icon.rating {
  background: #fef0f5;
  color: #ec4899;
}

.stat-details {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 13px;
  color: #6c757d;
  margin-bottom: 4px;
  font-weight: 500;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #2c3e50;
  line-height: 1;
  letter-spacing: -1px;
}

/* 活动区域 */
.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(480px, 1fr));
  gap: 24px;
}

.activity-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  border: 1px solid #e9ecef;
  overflow: hidden;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #f1f3f5;
}

.activity-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.view-all-btn {
  background: none;
  border: none;
  color: #1a73e8;
  font-weight: 500;
  padding: 0;
  font-size: 14px;
  cursor: pointer;
  transition: color 0.2s;
}

.view-all-btn:hover {
  color: #1557b0;
}

.activity-content {
  padding: 24px;
  min-height: 280px;
}

.activity-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activity-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  border-radius: 8px;
  background: #f8f9fa;
  transition: background 0.2s;
}

.activity-item:hover {
  background: #f1f3f5;
}

.item-main {
  flex: 1;
  min-width: 0;
}

.item-title {
  font-size: 15px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 4px;
}

.item-subtitle {
  font-size: 13px;
  color: #6c757d;
}

.item-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 6px;
  margin-left: 16px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.status-badge.pending {
  background: #fff4e6;
  color: #f59e0b;
}

.status-badge.approved {
  background: #d1fae5;
  color: #059669;
}

.status-badge.rejected {
  background: #fee2e2;
  color: #dc2626;
}

.status-badge.cancelled {
  background: #f1f3f5;
  color: #6c757d;
}

.item-date {
  font-size: 12px;
  color: #adb5bd;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #adb5bd;
}

.empty-state svg {
  margin-bottom: 16px;
  opacity: 0.4;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
  color: #adb5bd;
}

@media (max-width: 1200px) {
  .activity-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .main-content {
    margin-left: 0;
    padding: 20px;
  }

  .content-header h1 {
    font-size: 24px;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
    gap: 12px;
  }

  .stat-card {
    flex-direction: column;
    align-items: flex-start;
    padding: 20px;
  }

  .stat-icon {
    width: 48px;
    height: 48px;
  }

  .stat-value {
    font-size: 28px;
  }
}

.stat-card-link {
  text-decoration: none;
  color: inherit;
}

.stat-card-link:hover {
  text-decoration: none;
  color: inherit;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}
  .activity-grid {
    grid-template-columns: 1fr;
  }

  .activity-item {
    flex-direction: column;
    gap: 12px;
  }

  .item-side {
    flex-direction: row;
    align-items: center;
    width: 100%;
    justify-content: space-between;
    margin-left: 0;
  }
</style>