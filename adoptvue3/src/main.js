import { createApp } from 'vue'
import App from './App.vue'
import router from './router/index.js'


// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/es/locale/lang/zh-cn'

const app = createApp(App)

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
