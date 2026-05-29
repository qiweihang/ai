<template>
  <div class="order-list">
    <div class="list-header">
      <button class="back-btn" @click="$router.push('/')">
        <span class="material-icons-round">arrow_back</span>
        返回
      </button>
      <h2 class="page-title">我的订单</h2>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="orders.length === 0" class="empty">
      <span class="material-icons-round">receipt_long</span>
      <p>暂无订单</p>
    </div>

    <div v-else class="order-items">
      <div v-for="order in orders" :key="order.id" class="order-item" @click="goToDetail(order.id)">
        <div class="order-top">
          <span class="order-no">{{ order.orderNo }}</span>
          <span class="order-status" :class="statusClass(order.status)">{{ order.statusDesc }}</span>
        </div>
        <div class="order-body">
          <img v-if="order.courseImage" :src="order.courseImage" class="order-img" alt="课程图片" />
          <div class="order-info">
            <h3 class="order-course-name">{{ order.courseName }}</h3>
            <p v-if="order.courseTeacher" class="order-teacher">{{ order.courseTeacher }}</p>
          </div>
          <div class="order-price">
            <span class="pay-amount">¥{{ order.payAmount }}</span>
            <span v-if="order.discountAmount > 0" class="original-price">¥{{ order.originalPrice }}</span>
          </div>
        </div>
        <div class="order-bottom">
          <span class="order-time">{{ formatTime(order.createTime) }}</span>
          <div class="order-actions">
            <button v-if="order.status === 0" class="btn-pay" @click.stop="handlePay(order)">立即支付</button>
            <button v-if="order.status === 0" class="btn-cancel" @click.stop="handleCancel(order)">取消</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList, payOrder, cancelOrder } from '../api/index.js'

const router = useRouter()
const orders = ref([])
const loading = ref(true)

onMounted(async () => {
  await loadOrders()
})

async function loadOrders() {
  loading.value = true
  try {
    orders.value = await getOrderList()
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

function formatTime(time) {
  if (!time) return ''
  return time.replace('T', ' ').substring(0, 19)
}

function goToDetail(id) {
  router.push(`/order/detail/${id}`)
}

async function handlePay(order) {
  try {
    await payOrder(order.id)
    await loadOrders()
    alert('支付成功')
  } catch (e) {
    alert(e.message || '支付失败')
  }
}

async function handleCancel(order) {
  if (!confirm('确定取消订单吗？')) return
  try {
    await cancelOrder(order.id)
    await loadOrders()
  } catch (e) {
    alert(e.message || '取消失败')
  }
}
</script>

<style scoped>
.order-list {
  width: 100vw;
  min-height: 100vh;
  background: var(--bg);
  padding: 24px 32px;
}

.list-header {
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

.empty {
  text-align: center;
  padding: 60px;
  color: var(--text-secondary);
}

.empty .material-icons-round {
  font-size: 48px;
  margin-bottom: 12px;
}

.order-items {
  max-width: 700px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.order-item {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.2s;
}

.order-item:hover {
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
}

.order-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-no {
  font-size: 12px;
  color: var(--text-secondary);
}

.order-status {
  font-size: 13px;
  font-weight: 600;
}

.status-unpaid {
  color: #f59e0b;
}

.status-paid {
  color: #10b981;
}

.status-cancelled {
  color: #9ca3af;
}

.order-body {
  display: flex;
  gap: 14px;
  align-items: center;
  margin-bottom: 12px;
}

.order-img {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 6px;
  flex-shrink: 0;
}

.order-info {
  flex: 1;
  min-width: 0;
}

.order-course-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-teacher {
  font-size: 12px;
  color: var(--text-secondary);
  margin: 0;
}

.order-price {
  text-align: right;
}

.pay-amount {
  font-size: 18px;
  font-weight: 700;
  color: #ef4444;
}

.original-price {
  display: block;
  font-size: 12px;
  color: var(--text-secondary);
  text-decoration: line-through;
}

.order-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid var(--border);
  padding-top: 12px;
}

.order-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.order-actions {
  display: flex;
  gap: 8px;
}

.btn-pay {
  padding: 6px 16px;
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-pay:hover {
  background: var(--primary-dark);
}

.btn-cancel {
  padding: 6px 16px;
  background: none;
  color: var(--text-secondary);
  border: 1px solid var(--border);
  border-radius: 6px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel:hover {
  color: #ef4444;
  border-color: #ef4444;
}
</style>
