<template>
  <div class="conversation-page">
    <div class="conversation-container">
      <!-- 左侧商家列表 -->
      <div class="seller-info">
        <div class="seller-header">
          <h3>商家列表</h3>
        </div>
        <div v-loading="loadingList" class="seller-content">
          <div v-if="conversations.length === 0" class="empty-list">
            <p>暂无商家对话</p>
          </div>
          <div
              v-for="conv in conversations"
              :key="conv.id"
              class="conversation-item"
              :class="{ active: currentConvId === conv.id, unread: conv.isUnread }"
              @click="selectConversation(conv)"
          >
            <div class="conv-avatar">
              <img :src="conv.sellerAvatar || 'https://via.placeholder.com/40'" alt="" />
              <span v-if="conv.isUnread" class="unread-dot"></span>
            </div>
            <div class="conv-info">
              <div class="conv-name">{{ conv.sellerName || '卖家 #' + conv.sellerId }}</div>
              <div class="conv-time">{{ formatTime(conv.lastUpdated) }}</div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧聊天区域 -->
      <div class="chat-area">
        <div v-if="!currentConvId" class="no-chat-selected">
          <el-empty description="选择一个对话开始聊天" />
        </div>
        <template v-else>
          <!-- 聊天头部 -->
          <div class="chat-header">
            <div class="header-content">
              <div class="seller-avatar">
                <img :src="currentConv?.sellerAvatar || 'https://via.placeholder.com/36'" alt="" />
              </div>
              <h3>{{ currentConv?.sellerName || '卖家 #' + currentConv?.sellerId }}</h3>
            </div>
          </div>

          <!-- 消息列表 -->
          <div class="messages-container" ref="messagesContainer">
            <div v-loading="loadingMessages" class="messages-list">
              <div
                  v-for="msg in messages"
                  :key="msg.id || msg.messageId || msg._id"
                  class="message-wrapper"
                  :class="{ 'message-mine': isMessageMine(msg) }"
              >
                <!-- 商家消息（左侧，白色背景） -->
                <div v-if="!isMessageMine(msg)" class="message-item message-left">
                  <div class="message-avatar">
                    <img :src="msg.senderAvatar || currentConv?.sellerAvatar || 'https://via.placeholder.com/32'" alt="" />
                  </div>
                  <div class="message-content-wrapper">
                    <div class="message-sender seller-sender">{{ getSenderName(msg) }}</div>
                    <div class="message-bubble bubble-white">
                      <div class="message-text">{{ getMessageContent(msg) }}</div>
                      <div class="message-time">{{ getMessageTime(msg) }}</div>
                    </div>
                  </div>
                </div>

                <!-- admin消息（右侧，绿色背景） -->
                <div v-else class="message-item message-right">
                  <div class="message-content-wrapper">
                    <div class="message-sender admin-sender">{{ getSenderName(msg) }}</div>
                    <div class="message-bubble bubble-green">
                      <div class="message-text">{{ getMessageContent(msg) }}</div>
                      <div class="message-time">{{ getMessageTime(msg) }}</div>
                    </div>
                  </div>
                  <div class="message-avatar">
                    <img :src="getUserAvatar()" alt="" />
                  </div>
                </div>
              </div>

              <div v-if="messages.length === 0" class="no-messages">
                <div class="empty-icon">💬</div>
                <p>开始对话吧</p>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="input-area">
            <el-input
                v-model="newMessage"
                placeholder="输入消息..."
                @keyup.enter="sendMessage"
                :disabled="sending"
                class="message-input"
            >
              <template #suffix>
                <el-button
                    type="primary"
                    @click="sendMessage"
                    :loading="sending"
                    :disabled="!newMessage.trim()"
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
import { ref, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const route = useRoute()

// 状态
const conversations = ref([])
const messages = ref([])
const currentConvId = ref(null)
const currentConv = ref(null)
const newMessage = ref('')
const loadingList = ref(false)
const loadingMessages = ref(false)
const sending = ref(false)
const messagesContainer = ref(null)

// 获取用户ID
const getUserId = () => {
  try {
    const raw = localStorage.getItem('auth_user')
    if (raw) {
      const user = JSON.parse(raw)
      return user?.id || user?.userId || null
    }
  } catch (e) {
    console.error('获取用户ID失败', e)
  }
  return null
}

// 辅助：判断消息是否是当前用户发送的（USER类型=我的消息，在右侧显示）
const isMessageMine = (msg) => {
  try {
    // 优先根据 sender_type 判断：USER=用户(我)，SELLER=商家
    const senderType = (msg.senderType ?? msg.sender_type ?? msg.type ?? '').toString().toUpperCase()

    // 如果是 USER 类型，说明是用户发送的，显示在右侧
    if (senderType === 'USER' || senderType === 'U') {
      return true
    }

    // 如果是 SELLER 类型，说明是商家发送的，显示在左侧
    if (senderType === 'SELLER' || senderType === 'S') {
      return false
    }

    // 如果没有 sender_type，再根据 sender_id 判断
    const myId = getUserId()
    if (myId != null) {
      if (msg.senderId != null && String(msg.senderId) === String(myId)) return true
      if (msg.sender_id != null && String(msg.sender_id) === String(myId)) return true
    }
  } catch (e) {
    console.error('判断消息发送者失败:', e)
  }
  return false
}

// 辅助：获取消息内容
const getMessageContent = (msg) => {
  if (!msg) return '消息内容为空'
  console.log('获取消息内容:', msg)
  return msg.content ??
      msg.messageContent ??
      msg.message_content ??
      msg.message ??
      msg.text ??
      (msg.id ? '消息加载中...' : '消息内容为空')
}

// 辅助：获取发送者名称
const getSenderName = (msg) => {
  if (!msg) return ''

  // 优先使用返回的 senderName 字段
  if (msg.senderName ?? msg.sender_name ?? msg.sender) {
    return msg.senderName ?? msg.sender_name ?? msg.sender
  }

  // 根据 sender_type 判断
  const senderType = (msg.senderType ?? msg.sender_type ?? msg.type ?? '').toString().toUpperCase()

  if (senderType === 'USER' || senderType === 'U') {
    return 'admin'  // 用户显示为 admin
  } else if (senderType === 'SELLER' || senderType === 'S') {
    // 商家显示商家名称
    return currentConv.value?.sellerName ?? ('卖家 #' + (currentConv.value?.sellerId ?? ''))
  }

  // 兜底逻辑
  return isMessageMine(msg) ? 'admin' : (currentConv.value?.sellerName ?? '商家')
}

// 辅助：获取消息时间并格式化
const getMessageTime = (msg) => {
  const ts = msg.sentAt ??
      msg.sent_at ??
      msg.createdAt ??
      msg.created_at ??
      msg.time ??
      msg.sentTime
  return formatTime(ts)
}

// 加载对话列表
const loadConversations = async () => {
  const userId = getUserId()
  if (!userId) {
    console.error('未获取到用户ID')
    ElMessage.error('请先登录')
    return
  }

  loadingList.value = true
  try {
    console.log('正在加载对话列表，用户ID:', userId)
    const res = await axios.get(`/api/conversations/user/${userId}`)
    console.log('对话列表响应:', res.data)
    conversations.value = res.data || []
    console.log('设置对话列表后:', conversations.value)
  } catch (e) {
    console.error('加载对话列表失败:', e)
    ElMessage.error('加载对话列表失败: ' + (e.message || '网络错误'))
  } finally {
    loadingList.value = false
  }
}

// 选择对话
const selectConversation = async (conv) => {
  console.log('选择对话:', conv)
  currentConvId.value = conv.id
  currentConv.value = conv
  await loadMessages(conv.id)

  // 标记为已读
  if (conv.isUnread) {
    try {
      await axios.put(`/api/conversations/${conv.id}/read`)
      conv.isUnread = false
    } catch (e) {
      console.error('标记已读失败:', e)
    }
  }
}

// 加载消息
const loadMessages = async (convId) => {
  if (!convId) {
    console.error('无效的对话ID:', convId)
    return
  }

  loadingMessages.value = true
  try {
    console.log('正在加载消息，对话ID:', convId)
    const res = await axios.get(`/api/conversations/${convId}/messages`)
    console.log('消息响应:', res.data)

    if (Array.isArray(res.data)) {
      console.log('消息数组长度:', res.data.length)
      if (res.data.length > 0) {
        console.log('第一条消息内容:', res.data[0])
        console.log('第一条消息完整对象:', JSON.stringify(res.data[0], null, 2))
      }
    }

    messages.value = res.data || []
    console.log('设置消息后:', messages.value)
    scrollToBottom()
  } catch (e) {
    console.error('加载消息失败:', e)
    ElMessage.error('加载消息失败: ' + (e.message || '网络错误'))
  } finally {
    loadingMessages.value = false
  }
}

// 发送消息
const sendMessage = async () => {
  if (!newMessage.value.trim() || !currentConvId.value) return

  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    return
  }

  sending.value = true
  try {
    const res = await axios.post(`/api/conversations/${currentConvId.value}/messages`, {
      content: newMessage.value,
      sender_type: 'USER',
      sender_id: userId
    })

    const added = res.data ?? {}
    if (added.content == null && added.messageContent) added.content = added.messageContent
    if (added.sender_id == null && added.senderId) added.sender_id = added.senderId

    messages.value.push(added)
    newMessage.value = ''
    scrollToBottom()
  } catch (e) {
    console.error('发送消息失败:', e)
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      if (messagesContainer.value instanceof HTMLElement) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
      else if (messagesContainer.value.$el) {
        messagesContainer.value.$el.scrollTop = messagesContainer.value.$el.scrollHeight
      }
      else if (messagesContainer.value.scrollTop !== undefined) {
        messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
      }
    }
  })
}

// 格式化时间
const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return ''
  const now = new Date()
  const diffDays = Math.floor((now - date) / (1000 * 60 * 60 * 24))

  if (diffDays === 0) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  } else if (diffDays === 1) {
    return '昨天'
  } else if (diffDays < 7) {
    return `${diffDays}天前`
  } else {
    return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
  }
}

// 初始化
onMounted(async () => {
  console.log('开始初始化聊天页面')
  await loadConversations()
  console.log('对话列表加载完成，数量:', conversations.value.length)

  const convId = route.query.id
  if (convId) {
    console.log('尝试选中指定对话ID:', convId)
    setTimeout(() => {
      const conv = conversations.value.find(c => c.id == convId)
      if (conv) {
        console.log('找到对话，开始选中:', conv)
        selectConversation(conv)
      } else {
        console.log('未找到指定ID的对话:', convId)
      }
    }, 100)
  } else if (conversations.value.length > 0) {
    console.log('选中第一个对话:', conversations.value[0])
    selectConversation(conversations.value[0])
  } else {
    console.log('没有找到任何对话')
  }
})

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
      let avatarUrl = user?.profilePic || '/default-avatar.png'
      
      // 如果是默认头像，直接返回
      if (avatarUrl === '/default-avatar.png') {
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
  return '/default-avatar.png'
}

</script>

<style scoped>
.conversation-page {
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

/* 左侧商家列表 */
.seller-info {
  width: 320px;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  background: white;
}

.seller-header {
  padding: 28px;
  border-bottom: 1px solid #e0e0e0;
  background: white;
}

.seller-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
}

.seller-content {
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

.conversation-item.unread {
  background: #fff3e0;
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

.unread-dot {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 12px;
  height: 12px;
  background: linear-gradient(135deg, #ff6b6b, #ee5a6f);
  border-radius: 50%;
  border: 2px solid white;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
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

.seller-avatar img {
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

.seller-sender {
  color: #7f8c8d;
}

.admin-sender {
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
.seller-content::-webkit-scrollbar,
.messages-container::-webkit-scrollbar {
  width: 6px;
}

.seller-content::-webkit-scrollbar-track,
.messages-container::-webkit-scrollbar-track {
  background: #f5f5f5;
}

.seller-content::-webkit-scrollbar-thumb,
.messages-container::-webkit-scrollbar-thumb {
  background: #c8e6c9;
  border-radius: 3px;
}

.seller-content::-webkit-scrollbar-thumb:hover,
.messages-container::-webkit-scrollbar-thumb:hover {
  background: #a5d6a7;
}
</style>