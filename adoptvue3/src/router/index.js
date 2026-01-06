import { createRouter, createWebHashHistory } from "vue-router";

// 方式1：统一懒加载（推荐，优化性能）
const routes = [
  {
    path: '/login',
    name: 'Login', // PascalCase 命名规范
    component: () => import("../views/login.vue"), // 修复文件路径大小写
    meta: { requiresAuth: false } // 登录页无需鉴权（显式声明更清晰）
  },
  {
    path: "/register",
    name: "Register", // 修正为 PascalCase
    component: () => import("../views/register.vue"), // 文件名已正确
    meta: { requiresAuth: false }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import("../views/home.vue"), // 修复文件路径大小写
    meta: { requiresAuth: true } // 需要登录鉴权
  },
  {
    path: '/seller-home',
    name: 'SellerHome',
    component: () => import("../views/Sellerhome.vue"),
    meta: { requiresAuth: true } // 需要登录鉴权
  },
  {
    path:'/progress',
    name:'Progress',
    component: () => import("../views/progress.vue"),
    meta: { requiresAuth: true }
  },
  {
    path:'/seller-progress',  // 添加卖家进度页面路由
    name:'SellerProgress',
    component: () => import("../views/SellerProgress.vue"),
    meta: { requiresAuth: true }
  },
  {
    path:'/Conversation',
    name:'Conversation',
    component: () => import("../views/Conversation.vue"),
    meta: { requiresAuth: true }
  },
  {
    path:'/my',
    name:'My',
    component: () => import("../views/my.vue"),
    meta: { requiresAuth: true }
  },
  {
    path: '/submit',  // 添加上架区路由
    name: 'Submit',
    component: () => import("../views/Submit.vue"),  // 指向新创建的Submit页面
    meta: { requiresAuth: true }
  },
  {
    path: '/MyPets',  // 我的宠物页面路由
    name: 'MyPets',
    component: () => import("../views/MyPets.vue"),
    meta: { requiresAuth: true }
  },
  {
    path: '/edit-pet/:id',  // 编辑宠物页面路由
    name: 'EditPet',
    component: () => import("../views/EditPet.vue"),
    meta: { requiresAuth: true },
    props: true
  },
  {
    path: '/seller-evaluations',  // 卖家评价管理页面路由
    name: 'SellerEvaluations',
    component: () => import("../views/SellerEvaluations.vue"),
    meta: { requiresAuth: true }
  },
  {
    path: '/seller',
    name: 'Seller',
    component: () => import("../views/Seller.vue"),
    meta: { requiresAuth: true }
  },
  {
    path: '/seller-conversation',  // 添加卖家聊天室路由
    name: 'SellerConversation',
    component: () => import("../views/SellerConversation.vue"),
    meta: { requiresAuth: true }
  },

  {
    path: '/seller/:id',
    name: 'SellerProfile',
    component: () => import("../views/SellerProfile.vue"),
    meta: { requiresAuth: true }
  },
  {
    path: '/adopt/:petId',
    name: 'AdoptionForm',
    component: () => import("../views/AdoptionForm.vue"),
    meta: { requiresAuth: true }
  },
  {
    path: '/',
    redirect: '/login' // 根路径重定向到登录路由（而非文件路径）
  },
  // 新增：404 路由（可选，增强健壮性）
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
];

const router = createRouter({
  history: createWebHashHistory(), // 使用 Hash 模式，避免后端必须支持 history API
  routes,
  // 可选：修复路由跳转后滚动到顶部
  scrollBehavior() {
    return { top: 0 };
  }
});

// 登录鉴权守卫（启用并添加调试日志）
router.beforeEach((to, from, next) => {
  console.log('[router] beforeEach -> to:', to.fullPath, 'from:', from.fullPath, 'requiresAuth:', !!to.meta?.requiresAuth)
  const token = localStorage.getItem('auth_token') || sessionStorage.getItem('auth_token')
  console.log('[router] token present?', !!token, token)

  // 目标页面需要鉴权，但无 Token → 跳转到登录页（携带回跳参数）
  if (to.meta && to.meta.requiresAuth && !token) {
    console.log('[router] redirecting to /login because auth required')
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  // 已登录状态下访问登录/注册页 → 直接跳转到主页
  if ((to.name === 'Login' || to.name === 'Register') && token) {
    console.log('[router] already logged in, redirect to /home')
    // 根据用户类型跳转到不同页面
    const userType = localStorage.getItem('user_type') || 'USER'
    if (userType === 'SELLER') {
      return next('/seller-home')
    } else {
      return next('/home')
    }
  }

  // 其他情况正常放行
  next()
})

export default router;