<template>
  <div class="chat-page">
    <div class="header">
      <button class="back-btn" @click="$router.push('/')">
        <span class="material-icons-round">arrow_back</span>
      </button>
      <div class="header-info">
        <h1>{{ sessionTitle }}</h1>
      </div>
      <div class="header-right">
        <div class="user-badge">
          <span class="material-icons-round">person</span>
          <span class="username">{{ username }}</span>
        </div>
        <button class="logout-btn" @click="handleLogout" title="退出登录">
          <span class="material-icons-round">logout</span>
        </button>
        <button class="history-btn" @click="toggleHistory">
          <span class="material-icons-round">history</span>
        </button>
      </div>
    </div>

    <div v-if="showHistory" class="history-panel">
      <div class="history-header">
        <h3>历史会话</h3>
        <button class="close-btn" @click="showHistory = false">
          <span class="material-icons-round">close</span>
        </button>
      </div>
      <div class="history-list" ref="historyListRef">
        <div v-if="!sessionList.length" class="history-empty">暂无历史会话</div>
        <div
          v-for="s in sessionList"
          :key="s.sessionId"
          class="history-item"
          :class="{ active: s.sessionId === sessionId }"
          @click="loadSession(s)"
        >
          <span class="history-title">{{ s.title || '新会话' }}</span>
          <button class="delete-btn" @click.stop="handleDeleteSession(s.sessionId)" title="删除">
            <span class="material-icons-round">close</span>
          </button>
        </div>
      </div>
    </div>

    <div class="messages" ref="messagesRef">
      <template v-for="(msg, i) in messages" :key="i">
        <ChatMessage
          :role="msg.role"
          :content="msg.content"
          :loading="msg.loading"
          :is-error="msg.isError"
          :course-info="msg.courseInfo"
        />
      </template>

      <div v-if="messages.length === 0 && examples.length" class="examples">
        <div class="examples-header">
          <p class="examples-hint">你可以试试这些问题</p>
          <button class="refresh-btn" @click="refreshExamples">
            <span class="material-icons-round">autorenew</span>
            换一换
          </button>
        </div>
        <button
          v-for="(ex, i) in examples"
          :key="i"
          class="example-card"
          @click="sendExample(ex)"
        >
          <span class="example-title">{{ ex.title }}</span>
          <span class="example-desc">{{ ex.describe }}</span>
        </button>
      </div>
    </div>

    <div class="input-bar">
      <textarea
        ref="inputRef"
        v-model="input"
        placeholder="输入你的问题..."
        rows="1"
        @keydown.enter.exact.prevent="send"
        @input="autoResize"
      ></textarea>
      <button v-if="streaming" class="send-btn stop-btn" @click="stop">
        <span class="material-icons-round">stop</span>
      </button>
      <button v-else class="send-btn" :disabled="!input.trim()" @click="send">
        <span class="material-icons-round">send</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  createSession, fetchHotExamples, fetchHistory,
  fetchSessionList, deleteSession,
  chatStream, stopChat, logout
} from '../api'
import ChatMessage from '../components/ChatMessage.vue'

const route = useRoute()
const router = useRouter()

const username = ref(localStorage.getItem('username') || '用户')
const sessionTitle = ref('AI助理')
const sessionId = ref('')
const examples = ref([])
const messages = ref([])
const input = ref('')
const streaming = ref(false)
const messagesRef = ref(null)
const inputRef = ref(null)

const showHistory = ref(false)
const sessionList = ref([])

async function handleLogout() {
  try {
    await logout()
  } catch (e) {
    // ignore
  }
  router.push('/login')
}

onMounted(async () => {
  const existingId = route.params.sessionId
  if (existingId) {
    await loadSessionById(existingId)
  } else {
    await initNewSession()
  }
})

async function initNewSession() {
  try {
    const data = await createSession(3)
    sessionId.value = data.sessionId
    sessionTitle.value = data.title || 'AI助理'
    examples.value = data.examples || []
  } catch (e) {
    console.error('创建会话失败:', e)
  }
}

async function loadSessionById(sid) {
  sessionId.value = sid
  try {
    const history = await fetchHistory(sid)
    if (history && history.length) {
      const firstUser = history.find(m => m.type === 'USER')
      sessionTitle.value = firstUser ? firstUser.content : 'AI助理'
      messages.value = history.map(m => ({
        role: m.type === 'USER' ? 'user' : 'assistant',
        content: m.content
      }))
    } else {
      sessionTitle.value = 'AI助理'
      messages.value = []
    }
    scrollToBottom()
  } catch (e) {
    console.error('加载历史记录失败:', e)
  }
}

async function loadSession(s) {
  showHistory.value = false
  examples.value = []
  await loadSessionById(s.sessionId)
  router.replace(`/chat/${s.sessionId}`)
}

async function toggleHistory() {
  showHistory.value = !showHistory.value
  if (showHistory.value) {
    try {
      sessionList.value = await fetchSessionList()
    } catch (e) {
      console.error('获取会话列表失败:', e)
    }
  }
}

async function handleDeleteSession(sid) {
  try {
    await deleteSession(sid)
    sessionList.value = sessionList.value.filter(s => s.sessionId !== sid)
    if (sid === sessionId.value) {
      messages.value = []
      sessionTitle.value = 'AI助理'
      examples.value = []
      await initNewSession()
      router.replace('/chat')
    }
  } catch (e) {
    console.error('删除会话失败:', e)
  }
}

function scrollToBottom() {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

function autoResize() {
  const el = inputRef.value
  if (el) {
    el.style.height = 'auto'
    el.style.height = Math.min(el.scrollHeight, 120) + 'px'
  }
}

async function refreshExamples() {
  try {
    examples.value = await fetchHotExamples(3)
  } catch (e) {
    console.error('获取热门问题失败:', e)
  }
}

function send() {
  const text = input.value.trim()
  if (!text || streaming.value) return
  doSend(text)
}

function sendExample(ex) {
  if (streaming.value) return
  doSend(ex.title)
}

function doSend(text) {
  input.value = ''
  autoResize()

  messages.value.push({ role: 'user', content: text })
  messages.value.push({ role: 'assistant', content: '', loading: true })
  streaming.value = true
  scrollToBottom()

  chatStream(
    text,
    sessionId.value,
    (chunk) => {
      const last = messages.value[messages.value.length - 1]
      last.content += chunk
      console.log('[doSend] onMessage, content length:', last.content.length)
      scrollToBottom()
    },
    () => {
      const last = messages.value[messages.value.length - 1]
      last.loading = false
      streaming.value = false
      scrollToBottom()
    },
    (errMsg) => {
      const last = messages.value[messages.value.length - 1]
      last.content = errMsg
      last.loading = false
      last.isError = true
      streaming.value = false
      scrollToBottom()
    },
    (paramData) => {
      const courses = Object.values(paramData)
      const last = messages.value[messages.value.length - 1]
      if (last && last.role === 'assistant' && courses.length) {
        last.courseInfo = courses[0]
      }
      scrollToBottom()
    }
  )
}

function stop() {
  stopChat(sessionId.value)
}
</script>

<style scoped>
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: var(--bg);
  position: relative;
}

.header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: var(--surface);
  border-bottom: 1px solid var(--border);
  flex-shrink: 0;
}

.back-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: transparent;
  color: var(--text);
  transition: background 0.2s;
}

.back-btn:hover {
  background: var(--bg);
}

.header-info {
  flex: 1;
}

.header-info h1 {
  font-size: 16px;
  font-weight: 600;
  line-height: 1.3;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 280px;
}

.history-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: transparent;
  color: var(--text);
  transition: background 0.2s;
  flex-shrink: 0;
}

.history-btn:hover {
  background: var(--bg);
}

.history-btn .material-icons-round {
  font-size: 22px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: var(--bg);
  border-radius: 16px;
  font-size: 13px;
}

.user-badge .material-icons-round {
  font-size: 16px;
  color: var(--primary);
}

.user-badge .username {
  color: var(--text);
  font-weight: 500;
}

.logout-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: transparent;
  color: var(--text-secondary);
  transition: all 0.2s;
}

.logout-btn:hover {
  background: #fee2e2;
  color: #ef4444;
}

.logout-btn .material-icons-round {
  font-size: 20px;
}

.history-panel {
  position: absolute;
  top: 65px;
  right: 12px;
  width: 320px;
  max-height: 60vh;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius);
  box-shadow: var(--shadow-lg);
  z-index: 50;
  display: flex;
  flex-direction: column;
}

.history-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid var(--border);
}

.history-header h3 {
  font-size: 14px;
  font-weight: 600;
}

.close-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: transparent;
  color: var(--text-secondary);
  transition: background 0.2s;
}

.close-btn:hover {
  background: var(--bg);
}

.close-btn .material-icons-round {
  font-size: 18px;
}

.history-list {
  overflow-y: auto;
  padding: 8px;
}

.history-empty {
  text-align: center;
  color: var(--text-secondary);
  font-size: 13px;
  padding: 24px 0;
}

.history-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background 0.15s;
  gap: 8px;
}

.history-item:hover {
  background: var(--bg);
}

.history-item.active {
  background: rgba(99, 102, 241, 0.08);
}

.history-title {
  flex: 1;
  font-size: 13px;
  color: var(--text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.delete-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: transparent;
  color: var(--text-secondary);
  flex-shrink: 0;
  opacity: 0;
  transition: all 0.15s;
}

.history-item:hover .delete-btn {
  opacity: 1;
}

.delete-btn:hover {
  background: #fee2e2;
  color: #ef4444;
}

.delete-btn .material-icons-round {
  font-size: 16px;
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
}

.examples {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.examples-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.examples-hint {
  font-size: 13px;
  color: var(--text-secondary);
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: transparent;
  color: var(--primary);
  font-size: 13px;
  border-radius: 16px;
  transition: all 0.2s;
}

.refresh-btn:hover {
  background: rgba(99, 102, 241, 0.08);
}

.refresh-btn .material-icons-round {
  font-size: 16px;
}

.example-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  padding: 14px 16px;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  text-align: left;
  transition: all 0.2s;
}

.example-card:hover {
  border-color: var(--primary-light);
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.12);
}

.example-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--text);
}

.example-desc {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

.input-bar {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  padding: 16px 20px;
  background: var(--surface);
  border-top: 1px solid var(--border);
  flex-shrink: 0;
}

.input-bar textarea {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-family: inherit;
  line-height: 1.5;
  resize: none;
  outline: none;
  transition: border-color 0.2s;
  max-height: 120px;
}

.input-bar textarea:focus {
  border-color: var(--primary);
}

.send-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  flex-shrink: 0;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  background: var(--primary-dark);
}

.send-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.send-btn .material-icons-round {
  font-size: 20px;
}

.stop-btn {
  background: #ef4444;
}

.stop-btn:hover {
  background: #dc2626;
}

</style>
