<template>
  <div class="course-page">
    <div class="header">
      <button class="back-btn" @click="$router.push('/')">
        <span class="material-icons-round">arrow_back</span>
      </button>
      <h1>课程管理</h1>
      <div class="header-right">
        <div class="user-badge">
          <span class="material-icons-round">person</span>
          <span class="username">{{ username }}</span>
        </div>
        <button class="logout-btn" @click="handleLogout" title="退出登录">
          <span class="material-icons-round">logout</span>
        </button>
      </div>
    </div>

    <div class="toolbar">
      <div class="search-bar">
        <input v-model="searchName" placeholder="课程名称" @keyup.enter="loadCourses" />
        <input v-model="searchTeacher" placeholder="授课老师" @keyup.enter="loadCourses" />
        <button class="btn btn-outline" @click="loadCourses">
          <span class="material-icons-round">search</span>
        </button>
      </div>
      <button class="btn btn-primary" @click="openForm()">
        <span class="material-icons-round">add</span>
        新增课程
      </button>
    </div>

    <div class="table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th>ID</th>
            <th>图片</th>
            <th>课程名称</th>
            <th>价格</th>
            <th>授课老师</th>
            <th>适用人群</th>
            <th>课程简介</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in courses" :key="c.id">
            <td>{{ c.id }}</td>
            <td><img v-if="c.imageUrl" :src="c.imageUrl" class="thumb" /><span v-else>-</span></td>
            <td>{{ c.name }}</td>
            <td>{{ c.price }}元</td>
            <td>{{ c.teacher }}</td>
            <td>{{ c.usePeople }}</td>
            <td class="desc-cell">{{ c.description }}</td>
            <td>
              <div class="action-btns">
                <button class="btn btn-sm btn-outline" @click="openForm(c)">编辑</button>
                <button class="btn btn-sm btn-danger" @click="handleDelete(c.id)">删除</button>
              </div>
            </td>
          </tr>
          <tr v-if="!courses.length">
            <td colspan="8" class="empty">暂无数据</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showForm" class="modal-mask" @click.self="showForm = false">
      <div class="modal">
        <h2>{{ form.id ? '编辑课程' : '新增课程' }}</h2>
        <div class="form-group">
          <label>课程名称</label>
          <input v-model="form.name" placeholder="请输入课程名称" />
        </div>
        <div class="form-group">
          <label>价格（元）</label>
          <input v-model="form.price" type="number" step="0.01" placeholder="0.00" />
        </div>
        <div class="form-group">
          <label>授课老师</label>
          <input v-model="form.teacher" placeholder="请输入授课老师" />
        </div>
        <div class="form-group">
          <label>适用人群</label>
          <input v-model="form.usePeople" placeholder="例如：初学者" />
        </div>
        <div class="form-group">
          <label>课程简介</label>
          <textarea v-model="form.description" rows="3" placeholder="请输入课程简介"></textarea>
        </div>
        <div class="form-group">
          <label>课程图片</label>
          <div class="upload-area">
            <div v-if="form.imageUrl" class="upload-preview">
              <img :src="form.imageUrl" alt="预览" />
              <button class="remove-btn" @click="form.imageUrl = ''">
                <span class="material-icons-round">close</span>
              </button>
            </div>
            <div v-else class="upload-trigger" @click="triggerUpload">
              <span class="material-icons-round">cloud_upload</span>
              <span>点击上传图片</span>
            </div>
            <input ref="fileInputRef" type="file" accept="image/*" class="hidden-input" @change="handleFileChange" />
          </div>
        </div>
        <div class="modal-actions">
          <button class="btn btn-outline" @click="showForm = false">取消</button>
          <button class="btn btn-primary" @click="handleSubmit">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { fetchCourseList, saveCourse, updateCourse, deleteCourse, uploadCourseImage, logout } from '../api'

const router = useRouter()
const username = ref(localStorage.getItem('username') || '用户')
const courses = ref([])
const searchName = ref('')
const searchTeacher = ref('')
const showForm = ref(false)
const form = ref({})
const fileInputRef = ref(null)
const uploading = ref(false)

async function handleLogout() {
  try {
    await logout()
  } catch (e) {
    // ignore
  }
  router.push('/login')
}

onMounted(() => loadCourses())

async function loadCourses() {
  try {
    courses.value = await fetchCourseList({
      name: searchName.value || undefined,
      teacher: searchTeacher.value || undefined
    })
  } catch (e) {
    console.error('加载课程失败:', e)
  }
}

function openForm(course) {
  if (course) {
    form.value = { ...course }
  } else {
    form.value = { name: '', price: 0, teacher: '', usePeople: '', description: '', imageUrl: '' }
  }
  showForm.value = true
}

async function handleSubmit() {
  try {
    if (form.value.id) {
      await updateCourse(form.value)
    } else {
      await saveCourse(form.value)
    }
    showForm.value = false
    loadCourses()
  } catch (e) {
    console.error('保存失败:', e)
  }
}

async function handleDelete(id) {
  if (!confirm('确定删除该课程？')) return
  try {
    await deleteCourse(id)
    loadCourses()
  } catch (e) {
    console.error('删除失败:', e)
  }
}

function triggerUpload() {
  fileInputRef.value?.click()
}

async function handleFileChange(e) {
  const file = e.target.files?.[0]
  if (!file) return
  if (uploading.value) return
  uploading.value = true
  try {
    const url = await uploadCourseImage(file)
    form.value.imageUrl = url
  } catch (err) {
    alert(err.message || '上传失败')
  } finally {
    uploading.value = false
    e.target.value = ''
  }
}
</script>

<style scoped>
.course-page {
  min-height: 100vh;
  background: var(--bg);
  padding: 0 32px 32px;
}

.header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 0;
}

.header h1 {
  font-size: 18px;
  font-weight: 600;
  flex: 1;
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
  background: var(--surface);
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
  background: var(--surface);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  gap: 12px;
}

.search-bar {
  display: flex;
  gap: 8px;
}

.search-bar input {
  padding: 8px 12px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-size: 13px;
  outline: none;
  width: 160px;
  transition: border-color 0.2s;
}

.search-bar input:focus {
  border-color: var(--primary);
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  border: none;
  border-radius: var(--radius-sm);
  font-size: 13px;
  font-family: inherit;
  cursor: pointer;
  transition: all 0.2s;
}

.btn .material-icons-round {
  font-size: 18px;
}

.btn-primary {
  background: var(--primary);
  color: #fff;
}

.btn-primary:hover {
  background: var(--primary-dark);
}

.btn-outline {
  background: var(--surface);
  color: var(--text);
  border: 1px solid var(--border);
}

.btn-outline:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.btn-danger {
  background: #fef2f2;
  color: #ef4444;
  border: 1px solid #fecaca;
}

.btn-danger:hover {
  background: #fee2e2;
}

.btn-sm {
  padding: 4px 10px;
  font-size: 12px;
}

.table-wrap {
  background: var(--surface);
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: var(--shadow);
}

.table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.table th {
  background: #f8fafc;
  padding: 12px 16px;
  text-align: left;
  font-weight: 600;
  color: var(--text-secondary);
  border-bottom: 1px solid var(--border);
}

.table td {
  padding: 12px 16px;
  border-bottom: 1px solid var(--border);
  color: var(--text);
}

.desc-cell {
  max-width: 200px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.action-btns {
  display: flex;
  gap: 6px;
}

.empty {
  text-align: center;
  color: var(--text-secondary);
  padding: 32px !important;
}

.thumb {
  width: 60px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
}

.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 100;
}

.modal {
  background: var(--surface);
  border-radius: var(--radius);
  padding: 24px;
  width: 460px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: var(--shadow-lg);
}

.modal h2 {
  font-size: 16px;
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 14px;
}

.form-group label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 4px;
  color: var(--text-secondary);
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid var(--border);
  border-radius: var(--radius-sm);
  font-size: 14px;
  font-family: inherit;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: var(--primary);
}

.form-group textarea {
  resize: vertical;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  margin-top: 20px;
}

.upload-area {
  position: relative;
}

.hidden-input {
  display: none;
}

.upload-trigger {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  width: 100%;
  height: 120px;
  border: 2px dashed var(--border);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: border-color 0.2s, color 0.2s;
}

.upload-trigger:hover {
  border-color: var(--primary);
  color: var(--primary);
}

.upload-trigger .material-icons-round {
  font-size: 28px;
}

.upload-preview {
  position: relative;
  width: 100%;
  height: 120px;
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.upload-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.remove-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  cursor: pointer;
  transition: background 0.2s;
}

.remove-btn:hover {
  background: rgba(0, 0, 0, 0.7);
}

.remove-btn .material-icons-round {
  font-size: 16px;
}
</style>
