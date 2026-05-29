<template>
  <div class="course-detail">
    <div class="detail-header">
      <button class="back-btn" @click="$router.back()">
        <span class="material-icons-round">arrow_back</span>
        返回
      </button>
    </div>

    <div v-if="loading" class="loading">加载中...</div>

    <div v-else-if="course" class="detail-content">
      <div class="detail-main">
        <img v-if="course.imageUrl" :src="course.imageUrl" class="detail-img" alt="课程图片" />
        <div class="detail-info">
          <h1 class="detail-name">{{ course.name }}</h1>
          <p v-if="course.teacher" class="detail-teacher">
            <span class="material-icons-round">person</span>
            {{ course.teacher }}
          </p>
          <p v-if="course.usePeople" class="detail-target">
            <span class="material-icons-round">group</span>
            适用人群：{{ course.usePeople }}
          </p>
          <p class="detail-price">¥{{ course.price }}</p>
          <p v-if="course.description" class="detail-desc">{{ course.description }}</p>
        </div>
      </div>

      <div class="detail-actions">
        <button v-if="purchased" class="btn-purchased" disabled>
          <span class="material-icons-round">check_circle</span>
          已购买
        </button>
        <button v-else class="btn-order" @click="goToOrder">
          <span class="material-icons-round">shopping_cart</span>
          立即下单
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCourseById, getBoughtCourseIds } from '../api/index.js'

const route = useRoute()
const router = useRouter()
const course = ref(null)
const loading = ref(true)
const purchased = ref(false)

onMounted(async () => {
  try {
    const id = route.params.id
    const [courseData, boughtIds] = await Promise.all([
      getCourseById(id),
      getBoughtCourseIds()
    ])
    course.value = courseData
    purchased.value = boughtIds.includes(Number(id))
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
})

function goToOrder() {
  router.push({ path: '/order/confirm', query: { courseId: course.value.id } })
}
</script>

<style scoped>
.course-detail {
  width: 100vw;
  min-height: 100vh;
  background: var(--bg);
  padding: 24px 32px;
}

.detail-header {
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

.loading {
  text-align: center;
  padding: 60px;
  color: var(--text-secondary);
}

.detail-content {
  max-width: 800px;
  margin: 0 auto;
}

.detail-main {
  display: flex;
  gap: 24px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.detail-img {
  width: 280px;
  height: 200px;
  object-fit: cover;
  border-radius: 8px;
  flex-shrink: 0;
}

.detail-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-name {
  font-size: 24px;
  font-weight: 700;
  color: var(--text);
  margin: 0;
}

.detail-teacher,
.detail-target {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
}

.detail-teacher .material-icons-round,
.detail-target .material-icons-round {
  font-size: 18px;
  color: var(--primary);
}

.detail-price {
  font-size: 28px;
  font-weight: 700;
  color: #ef4444;
  margin: 0;
}

.detail-desc {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin: 0;
}

.detail-actions {
  display: flex;
  justify-content: flex-end;
}

.btn-order {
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

.btn-order:hover {
  background: var(--primary-dark);
  transform: translateY(-1px);
}

.btn-purchased {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 32px;
  background: #e5e7eb;
  color: #9ca3af;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: not-allowed;
}
</style>
