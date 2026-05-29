<template>
  <div class="order-confirm">
    <div class="confirm-header">
      <button class="back-btn" @click="$router.back()">
        <span class="material-icons-round">arrow_back</span>
        返回
      </button>
      <h2 class="page-title">确认订单</h2>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="preview" class="confirm-content">
      <div class="course-card">
        <img v-if="preview.courseImage" :src="preview.courseImage" class="course-img" alt="课程图片" />
        <div class="course-body">
          <h3 class="course-name">{{ preview.courseName }}</h3>
          <p v-if="preview.courseTeacher" class="course-teacher">{{ preview.courseTeacher }}</p>
        </div>
      </div>

      <div class="coupon-section">
        <h3 class="section-title">优惠券</h3>
        <div v-if="preview.availableCoupons && preview.availableCoupons.length > 0" class="coupon-list">
          <div
            v-for="coupon in preview.availableCoupons"
            :key="coupon.id"
            class="coupon-item"
            :class="{ active: selectedCouponId === coupon.id }"
            @click="selectCoupon(coupon)"
          >
            <div class="coupon-info">
              <span class="coupon-name">{{ coupon.name }}</span>
              <span class="coupon-amount">-¥{{ coupon.amount }}</span>
            </div>
            <span class="material-icons-round coupon-check">
              {{ selectedCouponId === coupon.id ? 'check_circle' : 'radio_button_unchecked' }}
            </span>
          </div>
        </div>
        <p v-else class="no-coupon">暂无可用优惠券</p>
      </div>

      <div class="price-section">
        <div class="price-row">
          <span class="price-label">订单总价</span>
          <span class="price-value">¥{{ preview.originalPrice }}</span>
        </div>
        <div v-if="selectedCouponId" class="price-row discount">
          <span class="price-label">优惠金额</span>
          <span class="price-value">-¥{{ preview.discountAmount }}</span>
        </div>
        <div class="price-row total">
          <span class="price-label">实付金额</span>
          <span class="price-value">¥{{ preview.payAmount }}</span>
        </div>
      </div>

      <div class="confirm-actions">
        <button class="btn-confirm" :disabled="submitting" @click="submitOrder">
          <span class="material-icons-round">check</span>
          {{ submitting ? '提交中...' : '立即下单' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderPreview, createOrder } from '../api/index.js'

const route = useRoute()
const router = useRouter()
const preview = ref(null)
const loading = ref(true)
const submitting = ref(false)
const selectedCouponId = ref(null)

onMounted(async () => {
  try {
    const courseId = route.query.courseId
    preview.value = await orderPreview(courseId)
    if (preview.value.selectedCouponId) {
      selectedCouponId.value = preview.value.selectedCouponId
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

function selectCoupon(coupon) {
  if (selectedCouponId.value === coupon.id) {
    selectedCouponId.value = null
    preview.value.discountAmount = 0
    preview.value.payAmount = preview.value.originalPrice
    preview.value.couponName = null
  } else {
    selectedCouponId.value = coupon.id
    preview.value.discountAmount = coupon.amount
    preview.value.payAmount = Math.max(0, preview.value.originalPrice - coupon.amount)
    preview.value.couponName = coupon.name
    preview.value.selectedCouponId = coupon.id
  }
}

async function submitOrder() {
  submitting.value = true
  try {
    const order = await createOrder({
      courseId: Number(route.query.courseId),
      couponId: selectedCouponId.value
    })
    router.replace({ path: `/order/detail/${order.id}` })
  } catch (e) {
    alert(e.message || '下单失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.order-confirm {
  width: 100vw;
  min-height: 100vh;
  background: var(--bg);
  padding: 24px 32px;
}

.confirm-header {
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

.confirm-content {
  max-width: 600px;
  margin: 0 auto;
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

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text);
  margin: 0 0 12px;
}

.coupon-section {
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.coupon-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.coupon-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  border: 1px solid var(--border);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.coupon-item:hover {
  border-color: var(--primary);
}

.coupon-item.active {
  border-color: var(--primary);
  background: rgba(99, 102, 241, 0.05);
}

.coupon-info {
  display: flex;
  gap: 12px;
  align-items: center;
}

.coupon-name {
  font-size: 14px;
  color: var(--text);
  font-weight: 500;
}

.coupon-amount {
  font-size: 14px;
  color: #ef4444;
  font-weight: 600;
}

.coupon-check {
  font-size: 20px;
  color: var(--primary);
}

.no-coupon {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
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

.confirm-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-confirm {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 32px;
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-confirm:hover:not(:disabled) {
  background: var(--primary-dark);
  transform: translateY(-1px);
}

.btn-confirm:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
