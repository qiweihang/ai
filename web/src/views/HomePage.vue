<template>
  <div class="home">
    <div class="top-bar">
      <div class="user-info">
        <span class="material-icons-round">person</span>
        <span class="username">{{ username }}</span>
        <button class="logout-btn" @click="handleLogout">
          <span class="material-icons-round">logout</span>
          退出
        </button>
      </div>
      <button class="nav-btn" @click="$router.push('/courses')">
        <span class="material-icons-round">school</span>
        课程管理
      </button>
      <button class="nav-btn" @click="$router.push('/coupons')">
        <span class="material-icons-round">card_giftcard</span>
        领取优惠券
      </button>
      <button class="nav-btn" @click="$router.push('/orders')">
        <span class="material-icons-round">receipt_long</span>
        我的订单
      </button>
    </div>

    <button class="ai-btn" @click="$router.push('/chat')">
      <span class="material-icons-round">smart_toy</span>
      <span class="ai-btn-text">AI助理</span>
    </button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { logout } from '../api/index.js'

const router = useRouter()
const username = ref(localStorage.getItem('username') || '用户')

onMounted(() => {
  username.value = localStorage.getItem('username') || '用户'
})

async function handleLogout() {
  try {
    await logout()
  } catch (e) {
    // ignore
  }
  router.push('/login')
}
</script>

<style scoped>
.home {
  width: 100vw;
  height: 100vh;
  background: var(--bg);
  padding: 24px 32px;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-info .material-icons-round {
  font-size: 24px;
  color: var(--primary);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--text);
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: none;
  color: var(--text-secondary);
  border: 1px solid var(--border);
  border-radius: 6px;
  font-size: 13px;
  margin-left: 8px;
  transition: all 0.2s;
}

.logout-btn:hover {
  color: #ef4444;
  border-color: #ef4444;
}

.logout-btn .material-icons-round {
  font-size: 16px;
}

.nav-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 18px;
  background: var(--surface);
  color: var(--text);
  border: 1px solid var(--border);
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.2s;
}

.nav-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.ai-btn {
  position: fixed;
  bottom: 32px;
  left: 32px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: var(--primary);
  color: #fff;
  border-radius: 50px;
  font-size: 14px;
  font-weight: 500;
  box-shadow: var(--shadow-lg);
  transition: all 0.25s ease;
}

.ai-btn:hover {
  background: var(--primary-dark);
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(99, 102, 241, 0.35);
}

.ai-btn .material-icons-round {
  font-size: 20px;
}
</style>
