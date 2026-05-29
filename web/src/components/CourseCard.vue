<template>
  <div class="course-card" @click="$router.push(`/course/${info.id}`)">
    <img v-if="info.imageUrl" :src="info.imageUrl" class="course-img" alt="课程图片" />
    <div class="course-body">
      <h3 class="course-name">{{ info.name }}</h3>
      <p v-if="info.teacher" class="course-teacher">{{ info.teacher }}</p>
      <p class="course-price">¥{{ info.price }}</p>
    </div>
  </div>
</template>

<script setup>
defineProps({
  info: { type: Object, required: true }
})
</script>

<style scoped>
.course-card {
  display: flex;
  align-items: stretch;
  width: 320px;
  min-height: 100px;
  border-radius: 10px;
  overflow: hidden;
  background: var(--surface);
  border: 1px solid var(--border);
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.course-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.1);
}

.course-img {
  width: 110px;
  min-height: 100px;
  object-fit: cover;
  flex-shrink: 0;
}

.course-body {
  flex: 1;
  padding: 12px 14px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-width: 0;
}

.course-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  margin: 0 0 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.course-teacher {
  font-size: 12px;
  color: var(--text-secondary);
  margin: 0 0 6px;
}

.course-price {
  font-size: 16px;
  font-weight: 700;
  color: #ef4444;
  margin: 0;
}
</style>
