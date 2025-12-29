import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'
import axios from 'axios'

// 配置 axios 拦截器
axios.interceptors.request.use(
  config => {
    const token = localStorage.getItem('auth_token') || sessionStorage.getItem('auth_token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const app = createApp(App)

// Register all icons globally
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 配置全局警告处理器
app.config.warnHandler = (msg, instance, trace) => {
    // 过滤掉特定警告
    if (!msg.includes('type.text is about to be deprecated')) {
        console.warn('[Vue warn]', msg, instance, trace)
    }
}

app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
