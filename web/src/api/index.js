const AUTH_BASE = '/auth-api'
const ASK_BASE = '/api'
const COURSE_BASE = '/course-api'
const ORDER_BASE = '/order-api'

function getToken() {
  return localStorage.getItem('token')
}

function authHeaders() {
  const token = getToken()
  return token ? { 'Authorization': `Bearer ${token}` } : {}
}

function handleUnauthorized(res) {
  if (res.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('username')
    localStorage.removeItem('userId')
    window.location.href = '/login'
    throw new Error('未登录或登录已过期')
  }
}

// ==================== 认证相关 ====================

export async function login(data) {
  const res = await fetch(`${AUTH_BASE}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  })
  const json = await res.json()
  if (json.code && json.code !== 200) throw new Error(json.msg)
  return json.data || json
}

export async function register(data) {
  const res = await fetch(`${AUTH_BASE}/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(data)
  })
  const json = await res.json()
  if (json.code && json.code !== 200) throw new Error(json.msg)
  return json.data || json
}

export async function logout() {
  const res = await fetch(`${AUTH_BASE}/auth/logout`, {
    method: 'POST',
    headers: authHeaders()
  })
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('userId')
  return res.json()
}

// ==================== 会话相关 ====================

export async function createSession(n = 3) {
  const res = await fetch(`${ASK_BASE}/session?n=${n}`, {
    method: 'POST',
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function fetchHotExamples(n = 3) {
  const res = await fetch(`${ASK_BASE}/session/hot?n=${n}`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function fetchHistory(sessionId) {
  const res = await fetch(`${ASK_BASE}/session/${sessionId}`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  return res.json()
}

export async function fetchSessionList() {
  const res = await fetch(`${ASK_BASE}/session/list`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function deleteSession(sessionId) {
  const res = await fetch(`${ASK_BASE}/session/${sessionId}`, {
    method: 'DELETE',
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

// ==================== 聊天相关 ====================

export async function stopChat(sessionId) {
  await fetch(`${ASK_BASE}/chat/stop?sessionId=${sessionId}`, {
    method: 'POST',
    headers: authHeaders()
  })
}

export async function chatStream(question, sessionId, onMessage, onDone, onError, onParam) {
  try {
    const res = await fetch(`${ASK_BASE}/chat`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...authHeaders()
      },
      body: JSON.stringify({ question, sessionId })
    })

    if (res.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      localStorage.removeItem('userId')
      window.location.href = '/login'
      return
    }

    console.log('[chatStream] status:', res.status, 'ok:', res.ok, 'type:', res.type)

    if (!res.ok) {
      const text = await res.text().catch(() => '')
      console.error('[chatStream] error body:', text)
      onError && onError(`请求失败 (${res.status})`)
      onDone()
      return
    }

    const reader = res.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let eventCount = 0

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop()

      for (const line of lines) {
        const trimmed = line.trim()
        if (!trimmed || !trimmed.startsWith('data:')) continue

        const jsonStr = trimmed.slice(5).trim()
        if (!jsonStr) continue

        try {
          const event = JSON.parse(jsonStr)
          eventCount++
          console.log('[chatStream] event:', event)
          if (event.eventType === 1001) {
            if (event.eventData) onMessage(event.eventData)
          } else if (event.eventType === 1002) {
            console.log('[chatStream] STOP event received, total events:', eventCount)
            onDone()
            return
          } else if (event.eventType === 1003) {
            if (onParam) onParam(event.eventData)
          }
        } catch {
          // skip malformed lines
        }
      }
    }
    console.log('[chatStream] stream ended without STOP, total events:', eventCount)
  } catch (e) {
    console.error('[chatStream] network error:', e)
    onError && onError('网络连接失败，请检查网络')
  }
  onDone()
}

// ==================== 课程相关 ====================

export async function fetchCourseList(params = {}) {
  const query = new URLSearchParams()
  if (params.name) query.set('name', params.name)
  if (params.teacher) query.set('teacher', params.teacher)
  const qs = query.toString()
  const res = await fetch(`${COURSE_BASE}/course/list${qs ? '?' + qs : ''}`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function getCourseById(id) {
  const res = await fetch(`${COURSE_BASE}/course/${id}`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function saveCourse(course) {
  const res = await fetch(`${COURSE_BASE}/course`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...authHeaders()
    },
    body: JSON.stringify(course)
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function updateCourse(course) {
  const res = await fetch(`${COURSE_BASE}/course`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      ...authHeaders()
    },
    body: JSON.stringify(course)
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function deleteCourse(id) {
  const res = await fetch(`${COURSE_BASE}/course/${id}`, {
    method: 'DELETE',
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function uploadCourseImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  const res = await fetch(`${COURSE_BASE}/course/upload-image`, {
    method: 'POST',
    headers: authHeaders(),
    body: formData
  })
  handleUnauthorized(res)
  const json = await res.json()
  if (json.code !== 200) throw new Error(json.msg)
  return json.data
}

// ==================== 订单相关 ====================

export async function orderPreview(courseId, couponId) {
  const params = new URLSearchParams({ courseId })
  if (couponId) params.append('couponId', couponId)
  const res = await fetch(`${ORDER_BASE}/order/preview?${params}`, {
    method: 'POST',
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function createOrder(data) {
  const res = await fetch(`${ORDER_BASE}/order/create`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...authHeaders()
    },
    body: JSON.stringify(data)
  })
  handleUnauthorized(res)
  const json = await res.json()
  if (json.code !== 200) throw new Error(json.msg)
  return json.data
}

export async function payOrder(orderId) {
  const res = await fetch(`${ORDER_BASE}/order/pay/${orderId}`, {
    method: 'POST',
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  if (json.code !== 200) throw new Error(json.msg)
  return json.data
}

export async function cancelOrder(orderId) {
  const res = await fetch(`${ORDER_BASE}/order/cancel/${orderId}`, {
    method: 'POST',
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function getOrderDetail(orderId) {
  const res = await fetch(`${ORDER_BASE}/order/${orderId}`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function getOrderList() {
  const res = await fetch(`${ORDER_BASE}/order/list`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function getBoughtCourseIds() {
  const res = await fetch(`${ORDER_BASE}/order/bought`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

// ==================== 优惠券相关 ====================

export async function getAllCoupons() {
  const res = await fetch(`${ORDER_BASE}/coupon/list`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}

export async function claimCoupon(couponId) {
  const res = await fetch(`${ORDER_BASE}/coupon/claim/${couponId}`, {
    method: 'POST',
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  if (json.code !== 200) throw new Error(json.msg)
  return json.data
}

export async function getMyCoupons() {
  const res = await fetch(`${ORDER_BASE}/coupon/my`, {
    headers: authHeaders()
  })
  handleUnauthorized(res)
  const json = await res.json()
  return json.data
}
