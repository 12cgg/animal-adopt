<template>
  <div class="conversation-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>咨询对话</span>
          <el-button class="button" text @click="$router.back()">返回</el-button>
        </div>
      </template>
      <div class="chat-placeholder">
        <el-empty description="聊天功能开发中..." />
        <p v-if="targetId">正在与用户 ID: {{ targetId }} 建立连接...</p>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const targetId = ref(null)

onMounted(() => {
  targetId.value = route.query.targetId
})
</script>

<style scoped>
.conversation-page {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.chat-placeholder {
  text-align: center;
  padding: 40px 0;
}
</style>