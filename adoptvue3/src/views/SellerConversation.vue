<template>
  <div class="seller-conversation-page">
    <div class="conversation-container">
      <!-- 左侧用户列表 -->
      <div class="user-info">
        <div class="user-header">
          <h3>用户列表</h3>
        </div>
        <div class="user-content">
          <div v-if="users.length === 0" class="empty-list">
            <p>暂无用户对话</p>
          </div>
          <div
              v-for="user in users"
              :key="user.id"
              class="conversation-item"
              :class="{ active: selectedUser?.id === user.id }"
              @click="selectUser(user)"
          >
            <div class="conv-avatar">
              <img :src="user.avatar || '/uploads/avatars/1.png'" alt="" />
            </div>
            <div class="conv-info">
              <div class="conv-name">{{ user.name }}</div>
              <div class="conv-time">{{ formatTime(new Date()) }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧聊天区域 -->
      <div class="chat-area">
        <div v-if="!selectedUser" class="no-chat-selected">
          <el-empty description="选择一个用户开始聊天" />
        </div>
        <template v-else>
          <!-- 聊天头部 -->
          <div class="chat-header">
            <div class="header-content">
              <div class="user-avatar">
                <img :src="selectedUser.avatar || '/uploads/avatars/1.png'" alt="" />
              </div>
              <h3>{{ selectedUser.name }}</h3>
            </div>
          </div>

          <!-- 消息列表 -->
          <div class="messages-container" ref="messagesContainerRef">
            <div class="messages-list">
              <div
                  v-for="msg in currentMessages"
                  :key="msg.id"
                  class="message-wrapper"
                  :class="{ 'message-mine': isMessageMine(msg) }"
              >
                <!-- 用户消息 -->
                <div v-if="!isMessageMine(msg)" class="message-item message-left">
                  <div class="message-avatar">
                    <img :src="msg.senderAvatar || selectedUser.avatar || '/uploads/avatars/1.png'" alt="" />
                  </div>
                  <div class="message-content-wrapper">
                    <div class="message-sender user-sender">{{ selectedUser.name }}</div>
                    <div class="message-bubble bubble-white">
                      <div class="message-text">{{ msg.messageContent }}</div>
                      <div class="message-time">{{ formatTime(msg.sentAt) }}</div>
                    </div>
                  </div>
                </div>

                <!-- 商家消息 -->
                <div v-else class="message-item message-right">
                  <div class="message-content-wrapper">
                    <div class="message-sender seller-sender">我</div>
                    <div class="message-bubble bubble-green">
                      <div class="message-text">{{ msg.messageContent }}</div>
                      <div class="message-time">{{ formatTime(msg.sentAt) }}</div>
                    </div>
                  </div>
                  <div class="message-avatar">
                    <img :src="msg.senderAvatar || getSellerAvatar()" alt="" />
                  </div>
                </div>
              </div>

              <div v-if="currentMessages.length === 0" class="no-messages">
                <div class="empty-icon">💬</div>
                <p>开始对话吧</p>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="input-area">
            <el-input
                v-model="messageInput"
                placeholder="输入消息..."
                @keyup.enter="sendMessage"
                class="message-input"
            >
              <template #suffix>
                <el-button
                    type="primary"
                    @click="sendMessage"
                    :loading="sending"
                    :disabled="!messageInput.trim()"
                    class="send-button"
                    circle
                >
                  <span v-if="!sending">发送</span>
                </el-button>
              </template>
            </el-input>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { ElInput, ElButton, ElMessage, ElEmpty } from 'element-plus'
import axios from 'axios'

// 数据
const users = ref([])
const searchQuery = ref('')
const selectedUser = ref(null)
const messageInput = ref('')
const currentMessages = ref([])
const messagesContainerRef = ref(null)
const sending = ref(false)

// 计算属性
const filteredUsers = computed(() => {
  if (!searchQuery.value) {
    return users.value
  }
  return users.value.filter(user => 
    user.name.toLowerCase().includes(searchQuery.value.toLowerCase())
  )
})

// 方法
const loadUsers = async () => {
  try {
    // 从后端获取用户列表
    const response = await axios.get('/api/chat/users')
    users.value = (response.data || []).map(user => ({
      id: user.id,
      name: user.username || user.name,
      avatar: normalizeUserAvatar(user.profilePic || user.profile_pic)
    }))
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  }
}

const loadMessages = async (userId) => {
  try {
    // 从后端获取与特定用户的消息记录
    const response = await axios.get(`/api/chat/messages/${userId}`)
    // 保留后端可能返回的 senderAvatar 字段，优先使用它来显示头像
    currentMessages.value = (response.data || []).map(msg => {
      const rawAvatar = msg.senderAvatar || msg.sender_avatar || msg.sender_avatar_url || msg.profilePic || null
      return {
        id: msg.id,
        messageContent: msg.messageContent || msg.message_content || msg.message || msg.text,
        senderType: (msg.senderType || msg.sender_type || msg.type || '').toString().toUpperCase(), // 'SELLER' 或 'USER'
        sentAt: new Date(msg.sentAt || msg.sent_at || msg.sentAt || Date.now()),
        // normalize avatar (backend might store just filename)
        senderAvatar: normalizeAvatar(rawAvatar)
      }
    })
  } catch (error) {
    console.error('加载消息失败:', error)
    // 如果后端没有对应API，使用空数组
    currentMessages.value = []
  }
}

// Normalize avatar URL returned from backend
const normalizeAvatar = (url) => {
  if (!url) return null
  // already absolute URL or root-based path
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/')) return url
  // if backend stored a relative path or filename like "uploads/avatars/1.png" or "avatars/1.png" or "1.png"
  // ensure it becomes "/uploads/..."
  const cleaned = url.replace(/^\/+/, '')
  if (cleaned.startsWith('uploads/')) return '/' + cleaned
  return '/uploads/' + cleaned
}

// When mapping users list, normalize avatar as well
const normalizeUserAvatar = (a) => normalizeAvatar(a) || '/uploads/avatars/1.png'

// 方法
const selectUser = async (user) => {
  selectedUser.value = user
  await loadMessages(user.id)
  scrollToBottom()
}

const sendMessage = async () => {
  if (!messageInput.value.trim() || !selectedUser.value || sending.value) return
  
  sending.value = true
  try {
    // 发送消息到后端
    const newMessageData = {
      messageContent: messageInput.value,
      userId: selectedUser.value.id
    }
    
    const response = await axios.post('/api/chat/send', newMessageData)
    
    const newMessage = {
      id: response.data.id || Date.now(),
      messageContent: messageInput.value,
      senderType: 'SELLER',
      sentAt: new Date()
    }
    
    // 添加到当前消息列表
    currentMessages.value.push(newMessage)
    
    // 清空输入框
    messageInput.value = ''
    
    // 滚动到底部
    scrollToBottom()
    
    ElMessage.success('消息发送成功')
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送消息失败')
  } finally {
    sending.value = false
  }
}

const isMessageMine = (msg) => {
  // 判断是否是商家发送的消息（即当前用户发送的消息）
  return msg.senderType === 'SELLER'
}

const formatTime = (date) => {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  const now = new Date()
  const diffDays = Math.floor((now - d) / (1000 * 60 * 60 * 24))

  if (diffDays === 0) {
    return d.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays === 1) {
    return '昨天'
  } else if (diffDays < 7) {
    return `${diffDays}天前`
  } else {
    return d.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messagesContainerRef.value) {
    messagesContainerRef.value.scrollTop = messagesContainerRef.value.scrollHeight
  }
}

// 获取当前商家头像
const getSellerAvatar = () => {
  try {
    // 尝试从localStorage获取商家信息
    let sellerStr = localStorage.getItem('auth_user')
    if (!sellerStr) {
      // 尝试从sessionStorage获取商家信息
      sellerStr = sessionStorage.getItem('auth_user')
    }
    
    if (sellerStr) {
      const seller = JSON.parse(sellerStr)
      // 如果商家有头像，返回头像URL，否则返回默认头像
      let avatarUrl = seller?.profilePic || seller?.profile_pic || '/uploads/avatars/1.png'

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
    console.error('获取商家头像失败:', e)
  }
  
  // 如果获取失败，返回默认头像
  return '/uploads/avatars/1.png'
}

// 监听用户选择变化
watch(selectedUser, async (newUser) => {
  if (newUser) {
    await loadMessages(newUser.id)
    scrollToBottom()
  }
})

onMounted(async () => {
  await loadUsers()
  // 初始化时选择第一个用户
  if (users.value.length > 0) {
    await selectUser(users.value[0])
  }
})
</script>

<style scoped>
.seller-conversation-page {
  height: calc(100vh - 40px);
  padding: 20px;
  background: #f5f7fa;
}

.conversation-container {
  display: flex;
  height: 100%;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 左侧用户列表 */
.user-info {
  width: 320px;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  background: white;
}

.user-header {
  padding: 28px;
  border-bottom: 1px solid #e0e0e0;
  background: white;
}

.user-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.user-content {
  flex: 1;
  overflow-y: auto;
}

.empty-list {
  padding: 60px 20px;
  text-align: center;
  color: #95a5a6;
  font-size: 14px;
}

.conversation-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: white;
  margin: 0;
  border-bottom: 1px solid #f5f5f5;
}

.conversation-item:hover {
  background: #f8f9fa;
}

.conversation-item.active {
  background: #efefef;
  border-left: 3px solid #efefef;
  padding-left: 17px;
}

.conv-avatar {
  position: relative;
  margin-right: 14px;
}

.conv-avatar img {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  border: 2px solid #f0f0f0;
}

.conv-info {
  flex: 1;
  min-width: 0;
}

.conv-name {
  font-weight: 600;
  color: #2c3e50;
  font-size: 15px;
  margin-bottom: 4px;
}

.conv-time {
  font-size: 12px;
  color: #95a5a6;
}

/* 右侧聊天区域 */
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: white;
}

.no-chat-selected {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.chat-header {
  padding: 20px 24px;
  border-bottom: 1px solid #e0e0e0;
  background: white;
  box-shadow: none;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: 2px solid #f0f0f0;
}

.chat-header h3 {
  margin: 0;
  font-size: 17px;
  font-weight: 600;
  color: #2c3e50;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: #f5f7fa;
}

.messages-list {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.no-messages {
  text-align: center;
  color: #95a5a6;
  padding: 80px 20px;
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.message-wrapper {
  margin-bottom: 20px;
  animation: messageSlideIn 0.3s ease;
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-item {
  display: flex;
  gap: 10px;
}

.message-left {
  justify-content: flex-start;
}

.message-right {
  justify-content: flex-end;
}

.message-avatar img {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 2px solid #f0f0f0;
  flex-shrink: 0;
}

.message-content-wrapper {
  display: flex;
  flex-direction: column;
  max-width: 65%;
}

.message-sender {
  font-size: 12px;
  margin-bottom: 6px;
  padding: 0 4px;
  font-weight: 500;
}

.user-sender {
  color: #7f8c8d;
}

.seller-sender {
  text-align: right;
  color: #4caf50;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 16px;
  position: relative;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.2s ease;
}

.message-bubble:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.bubble-white {
  background: white;
  border: 1px solid #e8f5e9;
  border-bottom-left-radius: 4px;
}

.bubble-green {
  background: linear-gradient(135deg, #66bb6a 0%, #4caf50 100%);
  color: white;
  border-bottom-right-radius: 4px;
}

.message-text {
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
  margin-bottom: 6px;
}

.bubble-green .message-text {
  color: white;
}

.message-time {
  font-size: 11px;
  color: #bdc3c7;
  text-align: right;
}

.bubble-green .message-time {
  color: rgba(255, 255, 255, 0.8);
}

/* 输入区域 */
.input-area {
  padding: 20px 24px;
  border-top: 1px solid #e0e0e0;
  background: white;
  box-shadow: none;
}

.message-input {
  --el-input-border-radius: 24px;
}

.message-input :deep(.el-input__wrapper) {
  border-radius: 24px;
  padding: 12px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.message-input :deep(.el-input__wrapper):hover {
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.15);
}

.message-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.25);
  border-color: #4caf50;
}

.send-button {
  background: linear-gradient(135deg, #66bb6a 0%, #4caf50 100%);
  border: none;
  font-weight: 600;
  padding: 8px 24px;
  transition: all 0.3s ease;
}

.send-button:hover {
  background: linear-gradient(135deg, #4caf50 0%, #43a047 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.send-button:active {
  transform: translateY(0);
}

/* 滚动条美化 */
.user-content::-webkit-scrollbar,
.messages-container::-webkit-scrollbar {
  width: 6px;
}

.user-content::-webkit-scrollbar-track,
.messages-container::-webkit-scrollbar-track {
  background: #f5f5f5;
}

.user-content::-webkit-scrollbar-thumb,
.messages-container::-webkit-scrollbar-thumb {
  background: #c8e6c9;
  border-radius: 3px;
}

.user-content::-webkit-scrollbar-thumb:hover,
.messages-container::-webkit-scrollbar-thumb:hover {
  background: #a5d6a7;
}
</style>