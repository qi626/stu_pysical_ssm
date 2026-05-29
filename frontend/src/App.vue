<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import SearchBar from './components/SearchBar.vue'
import StudentForm from './components/StudentForm.vue'
import StudentTable from './components/StudentTable.vue'
import LoginForm from './components/LoginForm.vue'
import StudentDetail from './components/StudentDetail.vue'
import TestItemList from './components/TestItemList.vue'
import TestScoreEntry from './components/TestScoreEntry.vue'
import TestScoreStats from './components/TestScoreStats.vue'
import DataAnalysis from './components/DataAnalysis.vue'
import EvaluationWarning from './components/EvaluationWarning.vue'
import OrganizationManage from './components/OrganizationManage.vue'
import UserManage from './components/UserManage.vue'
import SystemSettings from './components/SystemSettings.vue'
import StudentPortal from './components/StudentPortal.vue'
import { createStudent, deleteStudent, fetchStudent, fetchStudentsPage, updateStudent, importStudents, exportStudents } from './api/student'
import { fetchMe, logoutAPI, changePassword } from './api/auth'

// Student list state
const students = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const keyword = ref('')
const className = ref('')
const department = ref('')

// Form state
const submitting = ref(false)
const mode = ref('create')
const message = reactive({ type: 'success', text: '' })
const form = ref(createDefaultForm())

// Detail modal
const detailStuNo = ref('')
const showDetail = ref(false)

// Import
const fileInput = ref(null)
const importing = ref(false)

// Auth state
const user = ref(null)
const showChangePwd = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

// Module switching
const activeModule = ref('students')

const averageScore = computed(() => {
  if (!students.value.length) return '0.0'
  const totalScore = students.value.reduce((sum, item) => sum + Number(item.score || 0), 0)
  return (totalScore / students.value.length).toFixed(1)
})

const isAdmin = computed(() => user.value?.role === 'ADMIN')

const MODULE_ROLES = {
  students: ['ADMIN', 'TEACHER', 'EDITOR'],
  testItems: ['ADMIN'],
  testScores: ['ADMIN', 'TEACHER', 'EDITOR'],
  testStats: ['ADMIN', 'TEACHER'],
  dataAnalysis: ['ADMIN', 'TEACHER'],
  evaluation: ['ADMIN', 'TEACHER'],
  organization: ['ADMIN'],
  userManage: ['ADMIN'],
  system: ['ADMIN']
}

const visibleModules = computed(() => {
  const role = user.value?.role
  if (!role) return []
  if (role === 'STUDENT') return []
  return Object.entries(MODULE_ROLES)
    .filter(([, roles]) => roles.includes(role))
    .map(([key]) => key)
})

onMounted(() => {
  checkLogin()
  window.addEventListener('auth:unauthorized', handleUnauthorized)
})

function handleUnauthorized() {
  user.value = null
}

async function checkLogin() {
  try {
    const result = await fetchMe()
    user.value = result.data
    if (result.data.role === 'STUDENT') {
      activeModule.value = 'studentPortal'
    } else {
      loadStudents()
    }
  } catch {
    user.value = null
  }
}

function onLoginSuccess(data) {
  user.value = data
  message.type = 'success'
  message.text = `欢迎回来，${data.nickname}`
  if (data.role === 'STUDENT') {
    activeModule.value = 'studentPortal'
  } else {
    activeModule.value = 'students'
    loadStudents()
  }
}

async function handleLogout() {
  try {
    await logoutAPI()
  } catch { /* ignore */ }
  user.value = null
  students.value = []
}

async function handleChangePwd() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    showMessage('error', '请填写完整')
    return
  }
  try {
    await changePassword(pwdForm.oldPassword, pwdForm.newPassword)
    showMessage('success', '密码修改成功，请重新登录')
    showChangePwd.value = false
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
  } catch (err) {
    showMessage('error', err.message)
  }
}

async function loadStudents() {
  loading.value = true
  try {
    const res = await fetchStudentsPage({
      page: page.value,
      pageSize: pageSize.value,
      keyword: keyword.value,
      className: className.value,
      department: department.value
    })
    students.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    showMessage('error', error.message)
  } finally {
    loading.value = false
  }
}

function handleSearch(filters) {
  keyword.value = filters.keyword || ''
  className.value = filters.className || ''
  department.value = filters.department || ''
  page.value = 1
  loadStudents()
}

function handleReset() {
  keyword.value = ''
  className.value = ''
  department.value = ''
  page.value = 1
  loadStudents()
}

function handlePageChange(p) {
  page.value = p
  loadStudents()
}

async function submitForm() {
  submitting.value = true
  try {
    const payload = { ...form.value }
    if (mode.value === 'edit') {
      await updateStudent(payload.stuNo, payload)
      showMessage('success', `学生 ${payload.stuNo} 更新成功`)
    } else {
      await createStudent(payload)
      showMessage('success', `学生 ${payload.stuNo} 添加成功`)
    }
    resetForm()
    await loadStudents()
  } catch (error) {
    showMessage('error', error.message)
  } finally {
    submitting.value = false
  }
}

async function handleEdit(stuNo) {
  try {
    const res = await fetchStudent(stuNo)
    form.value = { ...createDefaultForm(), ...res.data.student }
    mode.value = 'edit'
    showMessage('success', `已加载学生 ${stuNo} 的信息`)
  } catch (error) {
    showMessage('error', error.message)
  }
}

async function handleDelete(stuNo) {
  const confirmed = window.confirm(`确认删除学号为 ${stuNo} 的学生？`)
  if (!confirmed) return
  try {
    await deleteStudent(stuNo)
    showMessage('success', `学生 ${stuNo} 已删除`)
    if (mode.value === 'edit' && form.value.stuNo === stuNo) resetForm()
    await loadStudents()
  } catch (error) {
    showMessage('error', error.message)
  }
}

function handleDetail(stuNo) {
  detailStuNo.value = stuNo
  showDetail.value = true
}

function handleCloseDetail() {
  showDetail.value = false
  detailStuNo.value = ''
}

function handleExport() {
  exportStudents({
    keyword: keyword.value,
    className: className.value,
    department: department.value
  })
}

async function handleImport() {
  const files = fileInput.value?.files
  if (!files || !files.length) return
  importing.value = true
  try {
    const formData = new FormData()
    formData.append('file', files[0])
    const res = await importStudents(formData)
    showMessage('success', `导入完成：成功 ${res.data.success} 条，失败 ${res.data.fail} 条`)
    fileInput.value.value = ''
    await loadStudents()
  } catch (error) {
    showMessage('error', error.message)
  } finally {
    importing.value = false
  }
}

function triggerImport() { fileInput.value?.click() }
function resetForm() { form.value = createDefaultForm(); mode.value = 'create' }
function showMessage(type, text) { message.type = type; message.text = text }
function createDefaultForm() {
  return { stuNo: '', stuName: '', gender: '', age: 18, className: '', department: '', phone: '', enrollmentDate: '' }
}
</script>

<template>
  <LoginForm v-if="!user" @login-success="onLoginSuccess" />

  <div v-else class="page-shell">
    <!-- Top bar -->
    <div class="top-bar">
      <span class="top-bar__user">
        欢迎，<strong>{{ user.nickname }}</strong>
        <span class="top-bar__role">({{ user.role }})</span>
      </span>
      <div class="top-bar__actions">
        <input
          ref="fileInput"
          type="file"
          accept=".xlsx,.xls"
          style="display:none"
          @change="handleImport"
        />
        <button class="button button--small" :disabled="importing" @click="triggerImport">
          {{ importing ? '导入中...' : '导入 Excel' }}
        </button>
        <button class="button button--small button--ghost" @click="handleExport">导出 Excel</button>
        <button class="button button--ghost button--small" @click="showChangePwd = !showChangePwd">修改密码</button>
        <button class="button button--small button--danger" @click="handleLogout">退出登录</button>
      </div>
    </div>

    <!-- Change password panel -->
    <div v-if="showChangePwd" class="change-pwd-panel">
      <input v-model="pwdForm.oldPassword" class="input" type="password" placeholder="原密码" style="width:180px" />
      <input v-model="pwdForm.newPassword" class="input" type="password" placeholder="新密码" style="width:180px" />
      <button class="button button--primary button--small" @click="handleChangePwd">确认修改</button>
    </div>

    <!-- Module tabs -->
    <div class="module-tabs" v-if="user.role !== 'STUDENT'">
      <button v-if="visibleModules.includes('students')"
        :class="['module-tabs__btn', activeModule === 'students' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'students'"
      >基础档案</button>
      <button v-if="visibleModules.includes('testItems')"
        :class="['module-tabs__btn', activeModule === 'testItems' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'testItems'"
      >测试项管理</button>
      <button v-if="visibleModules.includes('testScores')"
        :class="['module-tabs__btn', activeModule === 'testScores' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'testScores'"
      >体测成绩</button>
      <button v-if="visibleModules.includes('testStats')"
        :class="['module-tabs__btn', activeModule === 'testStats' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'testStats'"
      >成绩统计</button>
      <button v-if="visibleModules.includes('dataAnalysis')"
        :class="['module-tabs__btn', activeModule === 'dataAnalysis' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'dataAnalysis'"
      >数据分析</button>
      <button v-if="visibleModules.includes('evaluation')"
        :class="['module-tabs__btn', activeModule === 'evaluation' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'evaluation'"
      >体质预警</button>
      <button v-if="visibleModules.includes('organization')"
        :class="['module-tabs__btn', activeModule === 'organization' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'organization'"
      >组织架构</button>
      <button v-if="visibleModules.includes('userManage')"
        :class="['module-tabs__btn', activeModule === 'userManage' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'userManage'"
      >用户管理</button>
      <button v-if="visibleModules.includes('system')"
        :class="['module-tabs__btn', activeModule === 'system' ? 'module-tabs__btn--active' : '']"
        @click="activeModule = 'system'"
      >系统设置</button>
    </div>

    <!-- Student module -->
    <template v-if="activeModule === 'students'">
    <header class="hero">
      <div class="hero__text">
        <p class="eyebrow">Vue 3 + Vite + Axios + Spring MVC REST API</p>
        <h1>学生体质信息管理系统</h1>
        <p class="hero__desc">基于 REST API 的学生体质信息管理，支持对学生信息进行增删改查操作</p>
      </div>
      <div class="hero__stats">
        <article class="stat-card"><span>学生总数</span><strong>{{ total }}</strong></article>
        <article class="stat-card"><span>平均成绩</span><strong>{{ averageScore }}</strong></article>
      </div>
    </header>

    <p v-if="message.text" :class="['message', `message--${message.type}`]">{{ message.text }}</p>

    <SearchBar :loading="loading" @search="handleSearch" @reset="handleReset" />
    <main class="layout-grid">
      <StudentForm v-model="form" :mode="mode" :submitting="submitting" @submit="submitForm" @cancel="resetForm" />
      <StudentTable
        :students="students"
        :loading="loading"
        :page="page"
        :page-size="pageSize"
        :total="total"
        @edit="handleEdit"
        @delete="handleDelete"
        @detail="handleDetail"
        @page-change="handlePageChange"
      />
    </main>

    <StudentDetail :stu-no="detailStuNo" :visible="showDetail" @close="handleCloseDetail" />
    </template>

    <!-- Test item module -->
    <TestItemList v-if="activeModule === 'testItems'" />

    <!-- Test score module -->
    <TestScoreEntry v-if="activeModule === 'testScores'" />

    <!-- Test score stats module -->
    <TestScoreStats v-if="activeModule === 'testStats'" />

    <!-- Data analysis module -->
    <DataAnalysis v-if="activeModule === 'dataAnalysis'" />

    <!-- Evaluation & warning module -->
    <EvaluationWarning v-if="activeModule === 'evaluation'" />

    <!-- Organization management module -->
    <OrganizationManage v-if="activeModule === 'organization'" />

    <!-- User management module -->
    <UserManage v-if="activeModule === 'userManage'" />

    <!-- System settings module -->
    <SystemSettings v-if="activeModule === 'system'" />

    <!-- Student portal -->
    <StudentPortal v-if="activeModule === 'studentPortal'" />
  </div>
</template>

<style scoped>
.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 24px;
  margin-bottom: 20px;
  border: 1px solid rgba(22, 50, 79, 0.08);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(12px);
}
.top-bar__role {
  font-size: 0.85rem;
  color: #64748b;
  margin-left: 4px;
}
.top-bar__actions {
  display: flex;
  gap: 10px;
  align-items: center;
}
.change-pwd-panel {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 16px;
  padding: 16px;
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.6);
}
.module-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  padding: 4px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  border: 1px solid rgba(22, 50, 79, 0.06);
}
.module-tabs__btn {
  flex: 1;
  padding: 10px 20px;
  border: none;
  border-radius: 10px;
  background: transparent;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  color: #64748b;
  transition: all 0.2s;
}
.module-tabs__btn--active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
</style>
