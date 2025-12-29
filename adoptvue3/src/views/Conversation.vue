<template>
  <div class="conversation-page">
    <div class="conversation-container">
      <!-- 左侧对话列表 -->
      <div class="conversation-list">
        <div class="list-header">
          <h3>我的对话</h3>
        </div>
        <div v-loading="loadingList" class="list-content">
          <div v-if="conversations.length === 0" class="empty-list">
            <p>暂无对话</p>
          </div>
          <div 
            v-for="conv in conversations" 
            :key="conv.id" 
            class="conversation-item"
            :class="{ active: currentConvId === conv.id, unread: conv.isUnread }"
            @click="selectConversation(conv)"
          >
            <div class="conv-avatar">
              <img src="https://via.placeholder.com/40" alt="" />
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
            <h3>{{ currentConv?.sellerName || '卖家 #' + currentConv?.sellerId }}</h3>
          </div>
          
          <!-- 消息列表 -->
          <div class="messages-container" ref="messagesContainer">
            <div v-loading="loadingMessages" class="messages-list">
              <div 
                v-for="msg in messages" 
                :key="msg.id" 
                class="message-item"
                :class="{ 'message-mine': msg.senderType === 'USER' }"
              >
                <div class="message-bubble">
                  <div class="message-content">{{ msg.messageContent }}</div>
                  <div class="message-time">{{ formatTime(msg.sentAt) }}</div>
                </div>
              </div>
              <div v-if="messages.length === 0" class="no-messages">
                <p>暂无消息，发送第一条消息开始聊天吧！</p>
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
            />
            <el-button type="primary" @click="sendMessage" :loading="sending">发送</el-button>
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

// 加载对话列表
const loadConversations = async () => {
  const userId = getUserId()
  if (!userId) return
  
  loadingList.value = true
  try {
    const res = await axios.get(`/api/conversations/user/${userId}`)
    conversations.value = res.data || []
  } catch (e) {
    console.error('加载对话列表失败:', e)
  } finally {
    loadingList.value = false
  }
}

// 选择对话
const selectConversation = async (conv) => {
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
  loadingMessages.value = true
  try {
    const res = await axios.get(`/api/conversations/${convId}/messages`)
    messages.value = res.data || []
    scrollToBottom()
  } catch (e) {
    console.error('加载消息失败:', e)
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
    
    messages.value.push(res.data)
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
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 格式化时间
const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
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
  await loadConversations()
  
  // 如果有指定的对话 ID，自动选中
  const convId = route.query.id
  if (convId) {
    const conv = conversations.value.find(c => c.id == convId)
    if (conv) {
      selectConversation(conv)
    }
  }
})
</script>

<style scoped>
.conversation-page {
  height: calc(100vh - 40px);
  padding: 20px;
  background-color: #f5f5f5;
}

.conversation-container {
  display: flex;
  height: 100%;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

/* 左侧对话列表 */
.conversation-list {
  width: 280px;
  border-right: 1px solid #f0f0f0;
  display: flex;
  flex-direction: column;
}

.list-header {
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
}

.list-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.list-content {
  flex: 1;
  overflow-y: auto;
}

.empty-list {
  padding: 40px 20px;
  text-align: center;
  color: #999;
}

.conversation-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.conversation-item:hover {
  background-color: #f7f7f7;
}

.conversation-item.active {
  background-color: #e8f4ff;
}

.conversation-item.unread {
  background-color: #fff5f5;
}

.conv-avatar {
  position: relative;
  margin-right: 12px;
}

.conv-avatar img {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.unread-dot {
  position: absolute;
  top: 0;
  right: 0;
  width: 10px;
  height: 10px;
  background-color: #f56c6c;
  border-radius: 50%;
  border: 2px solid white;
}

.conv-info {
  flex: 1;
  min-width: 0;
}

.conv-name {
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.conv-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* 右侧聊天区域 */
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.no-chat-selected {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chat-header {
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.chat-header h3 {
  margin: 0;
  font-size: 16px;
  color: #333;
}

.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f7f8fa;
}

.messages-list {
  min-height: 100%;
}

.no-messages {
  text-align: center;
  color: #999;
  padding: 40px;
}

.message-item {
  margin-bottom: 16px;
  display: flex;
}

.message-item.message-mine {
  justify-content: flex-end;
}

.message-bubble {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 12px;
  background-color: white;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.message-mine .message-bubble {
  background-color: #409eff;
  color: white;
}

.message-content {
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.message-time {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
  text-align: right;
}

.message-mine .message-time {
  color: rgba(255, 255, 255, 0.7);
}

/* 输入区域 */
.input-area {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  gap: 12px;
}

.input-area .el-input {
  flex: 1;
}
</style>