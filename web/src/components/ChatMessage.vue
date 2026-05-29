<template>
  <div class="msg" :class="[role, { error: isError }]">
    <div class="bubble">
      <span v-if="role === 'assistant'" class="material-icons-round avatar">smart_toy</span>
      <div class="content">
        <span class="text">{{ content }}</span>
        <span v-if="loading" class="cursor">|</span>
        <div v-if="courseInfo" class="card-wrapper">
          <CourseCard :info="courseInfo" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import CourseCard from './CourseCard.vue'

defineProps({
  role: { type: String, required: true },
  content: { type: String, default: '' },
  loading: { type: Boolean, default: false },
  isError: { type: Boolean, default: false },
  courseInfo: { type: Object, default: null }
})
</script>

<style scoped>
.msg {
  display: flex;
  margin-bottom: 16px;
}

.msg.user {
  justify-content: flex-end;
}

.msg.assistant {
  justify-content: flex-start;
}

.bubble {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  max-width: 75%;
}

.avatar {
  font-size: 28px;
  color: var(--primary);
  flex-shrink: 0;
  margin-top: 2px;
}

.content {
  background: var(--surface);
  padding: 12px 16px;
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  line-height: 1.7;
  font-size: 14px;
  white-space: pre-wrap;
  word-break: break-word;
}

.msg.user .content {
  background: var(--primary);
  color: #fff;
}

.cursor {
  display: inline-block;
  color: var(--primary);
  font-weight: 300;
  animation: blink 0.8s infinite;
}

.msg.error .content {
  background: #fef2f2;
  color: #dc2626;
  border: 1px solid #fecaca;
}

.card-wrapper {
  margin-top: 10px;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}
</style>
