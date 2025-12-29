<template>
  <div class="seller-page">
    <el-card class="search-card">
      <div style="display:flex;gap:8px;align-items:center">
        <el-input v-model="q" placeholder="搜索流浪社区/卖家" @keyup.enter="search" clearable />
        <el-button type="primary" @click="search">搜索</el-button>
      </div>
    </el-card>

    <el-row gutter="20" style="margin-top:16px">
      <el-col :span="24">
        <el-card>
          <h3>卖家列表</h3>
          <div v-if="loading">加载中...</div>
          <div v-else>
            <div v-if="sellers.length === 0">暂无商家</div>
            <el-list>
              <el-list-item v-for="s in sellers" :key="s.id" @click="go(s.id)" style="cursor:pointer;display:flex;align-items:center;padding:10px;border-bottom:1px solid #f5f5f5">
                <img :src="s.avatar || '/default-avatar.png'" alt="avatar" style="width:56px;height:56px;border-radius:6px;object-fit:cover;margin-right:12px" />
                <div style="flex:1">
                  <div style="font-weight:600">{{ s.name }}</div>
                  <div style="color:#888;font-size:13px">{{ s.intro || '-' }}</div>
                </div>
                <div>
                  <el-button type="primary" size="small" @click.stop="go(s.id)">查看评价</el-button>
                </div>
              </el-list-item>
            </el-list>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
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
.search-card { padding:12px }
</style>