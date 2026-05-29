<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  fetchUsers, createUser, updateUser, setUserStatus, deleteUser
} from '../api/userManage.js'

const message = reactive({ type: '', text: '' })
function showMessage(type, text) {
  message.type = type; message.text = text
  setTimeout(() => { message.text = '' }, 3000)
}

const ROLE_MAP = {
  ADMIN: '超级管理员',
  TEACHER: '普通教师',
  EDITOR: '录入员',
  STUDENT: '学生'
}
const BACKEND_ROLES = ['ADMIN', 'TEACHER', 'EDITOR']

const users = ref([])
const formVisible = ref(false)
const editing = ref(false)
const form = reactive({
  id: null, username: '', password: '', nickname: '', role: 'TEACHER'
})

async function loadUsers() {
  try {
    const res = await fetchUsers()
    users.value = (res.data || []).filter(u => u.role !== 'STUDENT')
  } catch (e) {
    showMessage('error', '加载用户列表失败: ' + e.message)
  }
}

function openCreateForm() {
  editing.value = false
  form.id = null
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.role = 'TEACHER'
  formVisible.value = true
}

function openEditForm(user) {
  editing.value = true
  form.id = user.id
  form.username = user.username
  form.password = ''
  form.nickname = user.nickname
  form.role = user.role
  formVisible.value = true
}

async function handleSave() {
  if (!form.username.trim()) { showMessage('error', '用户名不能为空'); return }
  if (!form.nickname.trim()) { showMessage('error', '昵称不能为空'); return }
  if (!editing.value && (!form.password || form.password.length < 6)) {
    showMessage('error', '密码至少6位'); return
  }
  try {
    if (editing.value) {
      await updateUser(form.id, { nickname: form.nickname, role: form.role })
      showMessage('success', '用户更新成功')
    } else {
      await createUser({
        username: form.username, password: form.password,
        nickname: form.nickname, role: form.role
      })
      showMessage('success', '用户添加成功')
    }
    formVisible.value = false
    await loadUsers()
  } catch (e) {
    showMessage('error', e.message)
  }
}

async function handleToggleStatus(user) {
  const newStatus = user.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  if (!confirm(`确认${action}用户「${user.nickname}」？`)) return
  try {
    await setUserStatus(user.id, newStatus)
    showMessage('success', `${action}成功`)
    await loadUsers()
  } catch (e) {
    showMessage('error', e.message)
  }
}

async function handleDelete(user) {
  if (!confirm(`确认删除用户「${user.nickname}」？此操作不可恢复。`)) return
  try {
    await deleteUser(user.id)
    showMessage('success', '用户已删除')
    await loadUsers()
  } catch (e) {
    showMessage('error', e.message)
  }
}

onMounted(loadUsers)
</script>

<template>
  <div class="user-manage">
    <p v-if="message.text" :class="['message', `message--${message.type}`]">{{ message.text }}</p>

    <div class="section-header">
      <h3>后台账号管理</h3>
      <button class="button button--primary button--small" @click="openCreateForm">+ 添加账号</button>
    </div>

    <table class="data-table" v-if="users.length">
      <thead>
        <tr>
          <th>ID</th>
          <th>用户名</th>
          <th>昵称</th>
          <th>角色</th>
          <th>状态</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="u in users" :key="u.id">
          <td>{{ u.id }}</td>
          <td><strong>{{ u.username }}</strong></td>
          <td>{{ u.nickname }}</td>
          <td>
            <span :class="['role-badge', `role-badge--${u.role}`]">
              {{ ROLE_MAP[u.role] || u.role }}
            </span>
          </td>
          <td>
            <span :class="['status-badge', u.status === 1 ? 'status-badge--active' : 'status-badge--disabled']">
              {{ u.status === 1 ? '正常' : '已禁用' }}
            </span>
          </td>
          <td>{{ u.createdAt }}</td>
          <td>
            <button class="button button--xs button--ghost" @click="openEditForm(u)">编辑</button>
            <button
              :class="['button button--xs', u.status === 1 ? 'button--warning-ghost' : 'button--ghost']"
              @click="handleToggleStatus(u)"
            >{{ u.status === 1 ? '禁用' : '启用' }}</button>
            <button class="button button--xs button--danger-ghost" @click="handleDelete(u)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
    <div v-else class="empty-state">暂无后台账号</div>

    <!-- Create / Edit dialog -->
    <div v-if="formVisible" class="modal-overlay" @click.self="formVisible = false">
      <div class="modal">
        <h3>{{ editing ? '编辑账号' : '添加账号' }}</h3>

        <div class="form-row">
          <label>用户名</label>
          <input v-model="form.username" class="input" placeholder="登录账号" :disabled="editing" />
        </div>
        <div class="form-row">
          <label>昵称</label>
          <input v-model="form.nickname" class="input" placeholder="显示名称" />
        </div>
        <div class="form-row">
          <label>密码</label>
          <input v-model="form.password" class="input" type="password"
                 :placeholder="editing ? '留空则不修改' : '至少6位'" />
        </div>
        <div class="form-row">
          <label>角色</label>
          <select v-model="form.role" class="input">
            <option v-for="r in BACKEND_ROLES" :key="r" :value="r">{{ ROLE_MAP[r] }}</option>
          </select>
        </div>

        <div class="modal-actions">
          <button class="button button--primary" @click="handleSave">{{ editing ? '保存' : '添加' }}</button>
          <button class="button button--ghost" @click="formVisible = false">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.user-manage { padding: 0; }

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-header h3 { margin: 0; }

/* ── Badges ── */
.role-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 500;
}
.role-badge--ADMIN { background: #fef2f2; color: #dc2626; }
.role-badge--TEACHER { background: #eef2ff; color: #4f46e5; }
.role-badge--EDITOR { background: #f0fdf4; color: #16a34a; }
.role-badge--STUDENT { background: #f8fafc; color: #64748b; }

.status-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 500;
}
.status-badge--active { background: #f0fdf4; color: #16a34a; }
.status-badge--disabled { background: #fef2f2; color: #dc2626; }

/* ── Table ── */
.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 0.95rem;
}
.data-table th {
  padding: 10px 12px;
  text-align: left;
  font-weight: 600;
  color: #64748b;
  border-bottom: 2px solid #e2e8f0;
  font-size: 0.85rem;
  text-transform: uppercase;
  letter-spacing: 0.03em;
}
.data-table td {
  padding: 10px 12px;
  border-bottom: 1px solid #f1f5f9;
}
.data-table tbody tr:hover { background: #f8fafc; }

/* ── Buttons ── */
.button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px 20px;
  border: 1px solid transparent;
  border-radius: 8px;
  font-size: 0.95rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.15s;
  text-decoration: none;
  gap: 6px;
}
.button--primary { background: #2563eb; color: #fff; border-color: #2563eb; }
.button--primary:hover { background: #1d4ed8; }
.button--ghost { background: transparent; color: #64748b; border-color: #e2e8f0; }
.button--ghost:hover { background: #f1f5f9; }
.button--warning-ghost { background: transparent; color: #d97706; border-color: #e2e8f0; }
.button--warning-ghost:hover { background: #fffbeb; border-color: #fde68a; }
.button--danger-ghost { background: transparent; color: #ef4444; border-color: #e2e8f0; }
.button--danger-ghost:hover { background: #fef2f2; border-color: #fecaca; }
.button--small { padding: 6px 14px; font-size: 0.85rem; }
.button--xs { padding: 4px 10px; font-size: 0.8rem; border-radius: 6px; }

/* ── Modal ── */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.3);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 100;
}
.modal {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  min-width: 420px;
  max-width: 520px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}
.modal h3 { margin: 0 0 16px; }
.form-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.form-row label {
  width: 70px;
  font-weight: 500;
  color: #475569;
  flex-shrink: 0;
}
.modal-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 20px;
}

/* ── Input ── */
.input {
  flex: 1;
  padding: 8px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.95rem;
  outline: none;
  transition: border-color 0.15s;
  background: #fff;
}
.input:focus { border-color: #2563eb; box-shadow: 0 0 0 2px rgba(37,99,235,0.1); }
select.input { cursor: pointer; }

/* ── Message ── */
.message {
  padding: 10px 16px;
  border-radius: 8px;
  margin-bottom: 12px;
  font-size: 0.9rem;
}
.message--success { background: #f0fdf4; color: #16a34a; border: 1px solid #bbf7d0; }
.message--error { background: #fef2f2; color: #dc2626; border: 1px solid #fecaca; }

/* ── Empty state ── */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #94a3b8;
  font-size: 1rem;
}
</style>
