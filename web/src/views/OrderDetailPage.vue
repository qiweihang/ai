<template>
  <div class="order-detail">
    <div class="detail-header">
      <button class="back-btn" @click="$router.push('/orders')">
        <span class="material-icons-round">arrow_back</span>
        返回订单列表
      </button>
      <h2 class="page-title">订单详情</h2>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="order" class="detail-content">
      <div class="status-banner" :class="statusClass(order.status)">
        <span class="material-icons-round status-icon">{{ statusIcon(order.status) }}</span>
        <span class="status-text">{{ order.statusDesc }}</span>
      </div>

      <div class="course-card">
        <img v-if="order.courseImage" :src="order.courseImage" class="course-img" alt="课程图片" />
        <div class="course-body">
          <h3 class="course-name">{{ order.courseName }}</h3>
          <p v-if="order.courseTeacher" class="course-teacher">{{ order.courseTeacher }}</p>
        </div>
      </div>

      <div class="info-section">
        <div class="info-row">
          <span class="info-label">订单编号</span>
          <span class="info-value">{{ order.orderNo }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">下单时间</span>
          <span class="info-value">{{ formatTime(order.createTime) }}</span>
        </div>
        <div v-if="order.payTime" class="info-row">
          <span class="info-label">支付时间</span>
          <span class="info-value">{{ formatTime(order.payTime) }}</span>
        </div>
      </div>

      <div class="price-section">
        <div class="price-row">
          <span class="price-label">订单总价</span>
          <span class="price-value">¥{{ order.originalPrice }}</span>
        </div>
        <div v-if="order.couponName" class="price-row discount">
          <span class="price-label">优惠券（{{ order.couponName }}）</span>
          <span class="price-value">-¥{{ order.discountAmount }}</span>
        </div>
        <div class="price-row total">
          <span class="price-label">实付金额</span>
          <span class="price-value">¥{{ order.payAmount }}</span>
        </div>
      </div>

      <div v-if="order.status === 0" class="detail-actions">
        <button class="btn-cancel" @click="handleCancel">取消订单</button>
        <button class="btn-pay" @click="handlePay">立即支付</button>
      </div>

      <div v-if="order.status === 1" class="success-tip">
        <span class="material-icons-round">check_circle</span>
        <span>支付成功，课程已解锁</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, payOrder, cancelOrder } from '../api/index.js'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const loading = ref(true)

onMounted(async () => {
  await loadOrder()
})

async function loadOrder() {
  loading.value = true
  try {
    order.value = await getOrderDetail(route.params.id)
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function statusClass(status) {
  return {
    'status-unpaid': status === 0,
    'status-paid': status === 1,
    'status-cancelled': status === 2
  }
}

function statusIcon(status) {
  if (status === 0) return 'schedule'
  if (status === 1) return 'check_circle'
  return 'cancel'
}

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 19)
}

async function handlePay() {
  try {
    await payOrder(order.value.id)
    await loadOrder()
    alert('支付成功')
  } catch (e) {
    alert(e.message || '支付失败')
  }
}

async function handleCancel() {
  if (!confirm('确定取消订单吗？')) return
  try {
    await cancelOrder(order.value.id)
    await loadOrder()
  } catch (e) {
    alert(e.message || '取消失败')
  }
}
</script>

<style scoped>
.order-detail {
  width: 100vw;
  min-height: 100vh;
  background: var(--bg);
  padding: 24px 32px;
}

.detail-header {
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

.loading {
  text-align: center;
  padding: 60px;
  color: var(--text-secondary);
}

.detail-content {
  max-width: 600px;
  margin: 0 auto;
}

.status-banner {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 24px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.status-banner.status-unpaid {
  background: #fef3c7;
}

.status-banner.status-paid {
  background: #d1fae5;
}

.status-banner.status-cancelled {
  background: #f3f4f6;
}

.status-icon {
  font-size: 28px;
}

.status-unpaid .status-icon {
  color: #f59e0b;
}

.status-paid .status-icon {
  color: #10b981;
}

.status-cancelled .status-icon {
  color: #9ca3af;
}

.status-text {
  font-size: 18px;
  font-weight: 600;
  color: var(--text);
}

.course-card {
  display: flex;
  gap: 16px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.course-img {
  width: 120px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}

.course-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 8px;
}

.course-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text);
  margin: 0;
}

.course-teacher {
  font-size: 13px;
  color: var(--text-secondary);
  margin: 0;
}

.info-section {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
}

.info-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.info-value {
  font-size: 14px;
  color: var(--text);
}

.price-section {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 24px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
}

.price-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.price-value {
  font-size: 14px;
  color: var(--text);
  font-weight: 500;
}

.price-row.discount .price-value {
  color: #ef4444;
}

.price-row.total {
  border-top: 1px solid var(--border);
  margin-top: 8px;
  padding-top: 12px;
}

.price-row.total .price-label {
  font-size: 16px;
  font-weight: 600;
  color: var(--text);
}

.price-row.total .price-value {
  font-size: 20px;
  font-weight: 700;
  color: #ef4444;
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.btn-pay {
  padding: 12px 28px;
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-pay:hover {
  background: var(--primary-dark);
}

.btn-cancel {
  padding: 12px 28px;
  background: none;
  color: var(--text-secondary);
  border: 1px solid var(--border);
  border-radius: 8px;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  color: #ef4444;
  border-color: #ef4444;
}

.success-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px;
  background: #d1fae5;
  border-radius: 8px;
  font-size: 14px;
  color: #059669;
  font-weight: 500;
}

.success-tip .material-icons-round {
  font-size: 20px;
}
</style>
