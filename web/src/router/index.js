import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/LoginPage.vue') },
  { path: '/', name: 'Home', component: () => import('../views/HomePage.vue') },
  { path: '/chat', name: 'Chat', component: () => import('../views/ChatPage.vue') },
  { path: '/chat/:sessionId', name: 'ChatHistory', component: () => import('../views/ChatPage.vue') },
  { path: '/courses', name: 'Courses', component: () => import('../views/CoursePage.vue') },
  { path: '/course/:id', name: 'CourseDetail', component: () => import('../views/CourseDetailPage.vue') },
  { path: '/order/confirm', name: 'OrderConfirm', component: () => import('../views/OrderConfirmPage.vue') },
  { path: '/order/detail/:id', name: 'OrderDetail', component: () => import('../views/OrderDetailPage.vue') },
  { path: '/orders', name: 'OrderList', component: () => import('../views/OrderListPage.vue') },
  { path: '/coupons', name: 'Coupons', component: () => import('../views/CouponPage.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')

  if (to.path === '/login') {
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
