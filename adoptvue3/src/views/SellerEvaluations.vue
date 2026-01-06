<template>
  <div class="seller-evaluations">
    <div class="header">
      <h1>评价管理</h1>
      <p>查看和回复用户对您发布的宠物的评价</p>
    </div>

    <el-card class="evaluation-list">
      <div v-if="loading" class="loading">
        <el-skeleton :rows="4" animated />
      </div>
      <div v-else-if="evaluations.length === 0" class="empty-state">
        <p>暂无评价</p>
      </div>
      <div v-else>
        <div v-for="evaluation in evaluations" :key="evaluation.id" class="evaluation-card">
          <div class="evaluation-header">
            <div class="user-info">
              <div class="user-avatar">
                <el-avatar :size="40" :src="evaluation.userAvatar" />
              </div>
              <div class="user-details">
                <div class="user-name">{{ evaluation.userName || '匿名用户' }}</div>
                <div class="evaluation-date">{{ formatDate(evaluation.dateSubmitted) }}</div>
              </div>
            </div>
            <div class="rating-info">
              <div class="rating">
                <el-rate 
                  v-model="evaluation.totalRating" 
                  :max="5" 
                  disabled 
                  show-score 
                  score-template="{value}分"
                  :colors="['#F7BA2A', '#F7BA2A', '#F7BA2A']"
                />
              </div>
              <div class="rating-breakdown">
                <span>健康：{{ evaluation.healthRating }}分</span>
                <span>流程：{{ evaluation.processRating }}分</span>
                <span>服务：{{ evaluation.serviceRating }}分</span>
              </div>
            </div>
          </div>

          <div class="evaluation-content">
            <p>{{ evaluation.comment }}</p>
          </div>

          <div v-if="evaluation.mediaUrls && evaluation.mediaUrls.length > 0" class="evaluation-images">
            <el-image 
              v-for="(image, index) in evaluation.mediaUrls" 
              :key="index"
              :src="image" 
              :preview-src-list="evaluation.mediaUrls"
              :initial-index="index"
              fit="cover"
              class="evaluation-image"
              :preview-teleported="true"
            />
          </div>

          <div class="pet-info">
            <el-tag type="info" size="small">宠物：{{ evaluation.petName }}</el-tag>
          </div>

          <!-- 回复区域 -->
          <div class="replies-section">
            <div v-if="evaluation.replies && evaluation.replies.length > 0" class="replies-list">
              <div 
                v-for="reply in evaluation.replies" 
                :key="reply.id" 
                class="reply-item"
              >
                <div class="reply-header">
                  <span class="reply-author">{{ reply.user_id === 0 ? '商家回复' : (reply.user_name || '用户回复') }}</span>
                  <span class="reply-date">{{ formatDate(reply.date_submitted || reply.dateSubmitted) }}</span>
                </div>
                <div class="reply-content">{{ reply.content }}</div>
              </div>
            </div>

            <!-- 回复输入框 -->
            <div class="reply-input">
              <el-input
                v-model="replyInputs[evaluation.id]"
                :placeholder="evaluation.replies && evaluation.replies.length > 0 ? '追加回复...' : '回复此评价...'"
                type="textarea"
                :rows="2"
                maxlength="500"
                show-word-limit
              />
              <div class="reply-actions">
                <el-button 
                  size="small" 
                  type="primary" 
                  @click="submitReply(evaluation.id)"
                  :disabled="!replyInputs[evaluation.id] || replyInputs[evaluation.id].trim() === ''"
                >
                  回复
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const evaluations = ref([])
const replyInputs = ref({})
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

// 加载评价列表
const loadEvaluations = async () => {
  loading.value = true
  try {
    const sellerId = getSellerId()
    if (!sellerId) {
      ElMessage.error('请先登录')
      return
    }

    // 从后端获取与该卖家相关的所有评价
    const response = await axios.get(`/api/sellers/${sellerId}/evaluations`)
    // 这里需要获取宠物信息以确定哪些评价属于当前卖家
    const allEvaluations = response.data.items || []
    
    // 筛选属于当前卖家宠物的评价
    const sellerEvaluations = allEvaluations
    
    // 获取用户信息和宠物信息
    for (const ev of sellerEvaluations) {
      // 计算总评分
      ev.totalRating = ((ev.healthRating + ev.processRating + ev.serviceRating) / 3).toFixed(1)
      
      // 获取宠物名称
      try {
        const petResponse = await axios.get(`/api/pets/${ev.petId}`)
        ev.petName = petResponse.data.name || '未知宠物'
      } catch (err) {
        ev.petName = '未知宠物'
      }
      
      // 获取用户信息
      try {
        // 获取基础用户信息（用户名）
        const userResponse = await axios.get(`/api/users/${ev.userId}`)
        ev.userName = userResponse.data.username || `用户${ev.userId}`

        // 优先通过专门的 avatar-url 接口获取头像（此接口会优先使用数据库 profile_pic，
        // 如果没有则在 uploads/avatars 中查找已上传的文件）
        try {
          const avatarResp = await axios.get(`/api/users/${ev.userId}/avatar-url`)
          const avatarUrl = avatarResp.data?.avatarUrl ?? null
          // 如果接口返回了 avatarUrl，就使用它；否则回退到 user.profilePic（可能为 null）
          ev.userAvatar = avatarUrl || userResponse.data.profilePic || '/uploads/avatars/1.png'
        } catch (err) {
          // 出错时使用数据库中的 profilePic 或默认图
          ev.userAvatar = userResponse.data.profilePic || '/uploads/avatars/1.png'
        }
      } catch (err) {
        ev.userName = `用户${ev.userId}`
        ev.userAvatar = null
      }
      
      // 获取回复
      try {
        const repliesResponse = await axios.get(`/api/evaluations/${ev.id}/replies`)
        ev.replies = repliesResponse.data || []
      } catch (err) {
        ev.replies = []
      }
    }
    
    evaluations.value = sellerEvaluations
  } catch (error) {
    console.error('加载评价失败:', error)
    ElMessage.error('加载评价失败')
  } finally {
    loading.value = false
  }
}

// 提交回复
const submitReply = async (evaluationId) => {
  const content = replyInputs.value[evaluationId]?.trim()
  if (!content) {
    ElMessage.warning('请输入回复内容')
    return
  }

  try {
    // 由于是商家回复，我们可能需要一个不同的API端点或参数
    const response = await axios.post(`/api/sellers/evaluations/${evaluationId}/replies`, {
      content: content,
      isSeller: true  // 表示是商家回复
    })
    
    if (response.data && response.data.id) {
      ElMessage.success('回复成功')
      
      // 清空输入框
      replyInputs.value[evaluationId] = ''
      
      // 刷新评价列表以显示新回复
      await loadEvaluations()
    } else {
      ElMessage.error('回复失败')
    }
  } catch (error) {
    console.error('提交回复失败:', error)
    ElMessage.error('回复失败: ' + (error.response?.data?.message || error.message))
  }
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '未知时间'
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadEvaluations()
})
</script>

<style scoped>
.seller-evaluations {
  padding: 24px;
  max-width: 1000px;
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

.evaluation-list {
  margin-top: 16px;
}

.loading {
  padding: 20px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #95a5a6;
}

.evaluation-card {
  border: 1px solid #e0e0e0;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  background: white;
}

.evaluation-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 600;
  color: #2c3e50;
}

.evaluation-date {
  font-size: 12px;
  color: #95a5a6;
  margin-top: 4px;
}

.rating-info {
  text-align: right;
}

.rating-breakdown {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  font-size: 12px;
  color: #7f8c8d;
}

.evaluation-content {
  margin-bottom: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 6px;
  color: #34495e;
  line-height: 1.6;
}

.evaluation-images {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.evaluation-image {
  width: 100px;
  height: 100px;
  border-radius: 6px;
  cursor: pointer;
}

.pet-info {
  margin-bottom: 16px;
}

.replies-section {
  border-top: 1px solid #eee;
  padding-top: 16px;
}

.replies-list {
  margin-bottom: 16px;
}

.reply-item {
  background: #f0f9ff;
  border: 1px solid #d0ebff;
  border-radius: 6px;
  padding: 12px;
  margin-bottom: 12px;
}

.reply-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 12px;
  color: #6c757d;
}

.reply-author {
  font-weight: 600;
  color: #1976d2;
}

.reply-date {
  color: #95a5a6;
}

.reply-content {
  color: #34495e;
  line-height: 1.5;
}

.reply-input {
  margin-top: 16px;
}

.reply-actions {
  margin-top: 8px;
  text-align: right;
}
</style>