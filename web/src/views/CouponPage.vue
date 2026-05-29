<template>
  <div class="coupon-page">
    <div class="page-header">
      <button class="back-btn" @click="$router.push('/')">
        <span class="material-icons-round">arrow_back</span>
        返回
      </button>
      <h2 class="page-title">领取优惠券</h2>
    </div>

    <div class="tab-bar">
      <button class="tab-item" :class="{ active: activeTab === 'all' }" @click="activeTab = 'all'">可领取</button>
      <button class="tab-item" :class="{ active: activeTab === 'my' }" @click="activeTab = 'my'">我的优惠券</button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="activeTab === 'all'" class="coupon-list">
      <div v-if="allCoupons.length === 0" class="empty">暂无可领取的优惠券</div>
      <div v-for="coupon in allCoupons" :key="coupon.id" class="coupon-item">
        <div class="coupon-left">
          <span class="coupon-amount">¥{{ coupon.amount }}</span>
        </div>
        <div class="coupon-right">
          <h3 class="coupon-name">{{ coupon.name }}</h3>
          <button class="btn-claim" @click="handleClaim(coupon)">领取</button>
        </div>
      </div>
    </div>

    <div v-else class="coupon-list">
      <div v-if="myCoupons.length === 0" class="empty">暂无优惠券</div>
      <div v-for="coupon in myCoupons" :key="coupon.userCouponId" class="coupon-item" :class="{ used: coupon.status === 1 }">
        <div class="coupon-left">
          <span class="coupon-amount">¥{{ coupon.amount }}</span>
        </div>
        <div class="coupon-right">
          <h3 class="coupon-name">{{ coupon.name }}</h3>
          <span v-if="coupon.status === 1" class="coupon-used">已使用</span>
          <span v-else class="coupon-unused">未使用</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { getAllCoupons, claimCoupon, getMyCoupons } from '../api/index.js'

const activeTab = ref('all')
const allCoupons = ref([])
const myCoupons = ref([])
const loading = ref(false)

onMounted(() => {
  loadAllCoupons()
})

watch(activeTab, (tab) => {
  if (tab === 'all') loadAllCoupons()
  else loadMyCoupons()
})

async function loadAllCoupons() {
  loading.value = true
  try {
    allCoupons.value = await getAllCoupons()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function loadMyCoupons() {
  loading.value = true
  try {
    myCoupons.value = await getMyCoupons()
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function handleClaim(coupon) {
  try {
    await claimCoupon(coupon.id)
    alert('领取成功')
  } catch (e) {
    alert(e.message || '领取失败')
  }
}
</script>

<style scoped>
.coupon-page {
  width: 100vw;
  min-height: 100vh;
  background: var(--bg);
  padding: 24px 32px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 8px;
  font-size: 14px;
  color: var(--text);
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text);
  margin: 0;
}

.tab-bar {
  display: flex;
  gap: 4px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 10px;
  padding: 4px;
  margin-bottom: 24px;
  max-width: 400px;
}

.tab-item {
  flex: 1;
  padding: 10px 16px;
  background: none;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.tab-item.active {
  background: var(--primary);
  color: #fff;
}

.loading {
  text-align: center;
  padding: 60px;
  color: var(--text-secondary);
}

.empty {
  text-align: center;
  padding: 60px;
  color: var(--text-secondary);
}

.coupon-list {
  max-width: 500px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.coupon-item {
  display: flex;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.2s;
}

.coupon-item:hover {
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}

.coupon-item.used {
  opacity: 0.6;
}

.coupon-left {
  width: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  flex-shrink: 0;
}

.coupon-amount {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.coupon-right {
  flex: 1;
  padding: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.coupon-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
  margin: 0;
}

.btn-claim {
  padding: 6px 16px;
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-claim:hover {
  background: var(--primary-dark);
}

.coupon-used {
  font-size: 13px;
  color: #9ca3af;
  font-weight: 500;
}

.coupon-unused {
  font-size: 13px;
  color: #10b981;
  font-weight: 500;
}
</style>
