<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import {
  fetchConfigs, updateConfig,
  fetchTerms, createTerm, updateTerm, deleteTerm,
  fetchLoginLogs, fetchOperationLogs,
  backupDatabase, restoreDatabase
} from '../api/system.js'

const message = reactive({ type: '', text: '' })
function showMessage(type, text) {
  message.type = type; message.text = text
  setTimeout(() => { message.text = '' }, 3000)
}

const activeTab = ref('terms')

// ── Configs ──
const configs = ref([])
const configForm = reactive({})
const configSaving = ref(false)

async function loadConfigs() {
  try {
    const res = await fetchConfigs()
    configs.value = res.data || []
    configs.value.forEach(c => { configForm[c.configKey] = c.configValue || '' })
  } catch (e) { showMessage('error', '加载配置失败') }
}

async function saveConfig(key) {
  configSaving.value = true
  try {
    await updateConfig(key, configForm[key])
    showMessage('success', '保存成功')
  } catch (e) { showMessage('error', e.message) }
  finally { configSaving.value = false }
}

// ── Terms ──
const terms = ref([])
const termFormVisible = ref(false)
const termEditing = ref(false)
const termForm = reactive({
  id: null, termName: '', academicYear: '', semester: 1,
  isCurrent: 0, startDate: '', endDate: '', status: 1
})

async function loadTerms() {
  try {
    const res = await fetchTerms()
    terms.value = res.data || []
  } catch (e) { showMessage('error', '加载学期失败') }
}

function openTermForm(data) {
  if (data) {
    Object.assign(termForm, {
      id: data.id, termName: data.termName, academicYear: data.academicYear,
      semester: data.semester, isCurrent: data.isCurrent,
      startDate: data.startDate || '', endDate: data.endDate || '', status: data.status
    })
    termEditing.value = true
  } else {
    termForm.id = null; termForm.termName = ''; termForm.academicYear = ''
    termForm.semester = 1; termForm.isCurrent = 0
    termForm.startDate = ''; termForm.endDate = ''; termForm.status = 1
    termEditing.value = false
  }
  termFormVisible.value = true
}

async function saveTerm() {
  if (!termForm.termName.trim()) { showMessage('error', '学期名称不能为空'); return }
  if (!termForm.academicYear.trim()) { showMessage('error', '学年不能为空'); return }
  try {
    const payload = { ...termForm }
    if (termEditing.value) {
      await updateTerm(termForm.id, payload)
      showMessage('success', '学期更新成功')
    } else {
      await createTerm(payload)
      showMessage('success', '学期添加成功')
    }
    termFormVisible.value = false
    await loadTerms()
  } catch (e) { showMessage('error', e.message) }
}

async function removeTerm(id) {
  if (!confirm('确认删除该学期？')) return
  try {
    await deleteTerm(id)
    showMessage('success', '学期已删除')
    await loadTerms()
  } catch (e) { showMessage('error', e.message) }
}

const currentYear = new Date().getFullYear()
const yearOptions = computed(() => {
  const years = []
  for (let y = currentYear - 2; y <= currentYear + 2; y++) {
    years.push(`${y}-${y + 1}`)
  }
  return years
})

// ── Login logs ──
const loginLogs = ref([])
const loginPage = ref(1)
const loginTotal = ref(0)
const loginPageSize = ref(20)
const loginFilterUser = ref('')
const loginFilterStatus = ref('')

const loginTotalPages = computed(() => Math.max(1, Math.ceil(loginTotal.value / loginPageSize.value)))

async function loadLoginLogs() {
  try {
    const res = await fetchLoginLogs({
      page: loginPage.value, pageSize: loginPageSize.value,
      username: loginFilterUser.value || undefined,
      status: loginFilterStatus.value || undefined
    })
    loginLogs.value = res.data.records || []
    loginTotal.value = res.data.total || 0
  } catch (e) { showMessage('error', '加载登录日志失败') }
}

function searchLoginLogs() {
  loginPage.value = 1
  loadLoginLogs()
}

// ── Operation logs ──
const opLogs = ref([])
const opPage = ref(1)
const opTotal = ref(0)
const opPageSize = ref(20)
const opFilterType = ref('')

const opTotalPages = computed(() => Math.max(1, Math.ceil(opTotal.value / opPageSize.value)))
const OP_TYPE_MAP = { '': '全部', 'STU_INFO': '学生信息', 'TEST_SCORE': '体测成绩', 'TEST_ITEM': '测试项', 'USER': '用户' }

async function loadOpLogs() {
  try {
    const res = await fetchOperationLogs({
      page: opPage.value, pageSize: opPageSize.value,
      targetType: opFilterType.value || undefined
    })
    opLogs.value = res.data.records || []
    opTotal.value = res.data.total || 0
  } catch (e) { showMessage('error', '加载操作日志失败') }
}

function searchOpLogs() {
  opPage.value = 1
  loadOpLogs()
}

function formatOpAction(type) {
  const map = { INSERT: '新增', UPDATE: '修改', DELETE: '删除', DISABLE: '禁用', ENABLE: '启用', IMPORT: '导入' }
  return map[type] || type
}

function formatOpType(type) {
  return OP_TYPE_MAP[type] || type
}

// ── Backup / Restore ──
const backuping = ref(false)
const restoreFile = ref(null)
const restoring = ref(false)

async function handleBackup() {
  backuping.value = true
  try {
    const res = await backupDatabase()
    const blob = new Blob([res.data], { type: 'application/octet-stream' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    const ts = new Date().toISOString().slice(0, 19).replace(/[:-]/g, '')
    a.download = `backup_student_${ts}.sql`
    a.click()
    URL.revokeObjectURL(url)
    showMessage('success', '备份下载完成')
  } catch (e) { showMessage('error', '备份失败: ' + e.message) }
  finally { backuping.value = false }
}

async function handleRestore() {
  const file = restoreFile.value?.files?.[0]
  if (!file) { showMessage('error', '请选择备份文件'); return }
  if (!confirm('确认恢复数据？当前数据将被覆盖！')) return
  restoring.value = true
  try {
    const text = await file.text()
    await restoreDatabase(text)
    showMessage('success', '数据恢复成功，请重新登录')
    restoreFile.value.value = ''
  } catch (e) { showMessage('error', '恢复失败: ' + e.message) }
  finally { restoring.value = false }
}

onMounted(() => {
  loadConfigs()
  loadTerms()
})
</script>

<template>
  <div class="sys-settings">
    <p v-if="message.text" :class="['message', `message--${message.type}`]">{{ message.text }}</p>

    <!-- Sub-tabs -->
    <div class="sub-tabs">
      <button :class="['sub-tabs__btn', activeTab === 'terms' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'terms'">学期设置</button>
      <button :class="['sub-tabs__btn', activeTab === 'config' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'config'">系统参数</button>
      <button :class="['sub-tabs__btn', activeTab === 'oplog' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'oplog'">操作日志</button>
      <button :class="['sub-tabs__btn', activeTab === 'loginlog' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'loginlog'">登录日志</button>
      <button :class="['sub-tabs__btn', activeTab === 'backup' ? 'sub-tabs__btn--active' : '']"
              @click="activeTab = 'backup'">数据备份</button>
    </div>

    <!-- ══════════════ Test Term Settings ══════════════ -->
    <div v-if="activeTab === 'terms'" class="tab-content">
      <div class="section-header">
        <h3>学期 / 测试批次管理</h3>
        <button class="button button--primary button--small" @click="openTermForm(null)">+ 添加学期</button>
      </div>

      <table class="data-table" v-if="terms.length">
        <thead>
          <tr>
            <th>ID</th>
            <th>学期名称</th>
            <th>学年</th>
            <th>学期</th>
            <th>当前</th>
            <th>开始日期</th>
            <th>结束日期</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="t in terms" :key="t.id">
            <td>{{ t.id }}</td>
            <td><strong>{{ t.termName }}</strong></td>
            <td>{{ t.academicYear }}</td>
            <td>{{ t.semester === 1 ? '第一学期' : '第二学期' }}</td>
            <td>
              <span v-if="t.isCurrent" class="badge badge--primary">当前</span>
              <span v-else class="badge badge--muted">-</span>
            </td>
            <td>{{ t.startDate || '-' }}</td>
            <td>{{ t.endDate || '-' }}</td>
            <td>
              <span :class="['badge', t.status === 1 ? 'badge--success' : 'badge--danger']">
                {{ t.status === 1 ? '启用' : '关闭' }}
              </span>
            </td>
            <td>
              <button class="button button--xs button--ghost" @click="openTermForm(t)">编辑</button>
              <button class="button button--xs button--danger-ghost" @click="removeTerm(t.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state">暂无学期数据</div>

      <!-- Term form dialog -->
      <div v-if="termFormVisible" class="modal-overlay" @click.self="termFormVisible = false">
        <div class="modal">
          <h3>{{ termEditing ? '编辑学期' : '添加学期' }}</h3>
          <div class="form-row">
            <label>学期名称</label>
            <input v-model="termForm.termName" class="input" placeholder="如：2024-2025学年第一学期" />
          </div>
          <div class="form-row">
            <label>学年</label>
            <select v-model="termForm.academicYear" class="input">
              <option v-for="y in yearOptions" :key="y" :value="y">{{ y }}</option>
            </select>
          </div>
          <div class="form-row">
            <label>学期</label>
            <select v-model="termForm.semester" class="input">
              <option :value="1">第一学期</option>
              <option :value="2">第二学期</option>
            </select>
          </div>
          <div class="form-row">
            <label>设为当前</label>
            <label class="checkbox-label">
              <input type="checkbox" :checked="termForm.isCurrent === 1"
                     @change="termForm.isCurrent = $event.target.checked ? 1 : 0" />
              标记为当前学期
            </label>
          </div>
          <div class="form-row">
            <label>开始日期</label>
            <input v-model="termForm.startDate" class="input" type="date" />
          </div>
          <div class="form-row">
            <label>结束日期</label>
            <input v-model="termForm.endDate" class="input" type="date" />
          </div>
          <div class="form-row">
            <label>状态</label>
            <select v-model="termForm.status" class="input">
              <option :value="1">启用</option>
              <option :value="0">关闭</option>
            </select>
          </div>
          <div class="modal-actions">
            <button class="button button--primary" @click="saveTerm">保存</button>
            <button class="button button--ghost" @click="termFormVisible = false">取消</button>
          </div>
        </div>
      </div>
    </div>

    <!-- ══════════════ System Config ══════════════ -->
    <div v-if="activeTab === 'config'" class="tab-content">
      <div class="section-header">
        <h3>系统参数配置</h3>
      </div>

      <div class="config-list">
        <div v-for="cfg in configs" :key="cfg.configKey" class="config-item">
          <div class="config-label">
            <strong>{{ cfg.description }}</strong>
            <span class="config-key">{{ cfg.configKey }}</span>
          </div>
          <div class="config-input">
            <input v-if="cfg.configKey === 'system_name' || cfg.configKey === 'items_per_page'"
                   v-model="configForm[cfg.configKey]" class="input" />
            <textarea v-else v-model="configForm[cfg.configKey]" class="input" rows="3"
                      placeholder="暂无公告"></textarea>
          </div>
          <button class="button button--primary button--small" @click="saveConfig(cfg.configKey)"
                  :disabled="configSaving">保存</button>
        </div>
      </div>
    </div>

    <!-- ══════════════ Operation Logs ══════════════ -->
    <div v-if="activeTab === 'oplog'" class="tab-content">
      <div class="section-header">
        <h3>操作日志</h3>
        <div class="header-actions">
          <select v-model="opFilterType" class="input input--sm" @change="searchOpLogs">
            <option value="">全部类型</option>
            <option v-for="(label, val) in OP_TYPE_MAP" :key="val" :value="val" v-if="val">{{ label }}</option>
          </select>
          <button class="button button--small button--ghost" @click="loadOpLogs">刷新</button>
        </div>
      </div>

      <table class="data-table" v-if="opLogs.length">
        <thead>
          <tr><th>操作人</th><th>操作类型</th><th>操作对象</th><th>目标ID</th><th>详情</th><th>时间</th></tr>
        </thead>
        <tbody>
          <tr v-for="r in opLogs" :key="r.id">
            <td>{{ r.operator || '-' }}</td>
            <td><span :class="['badge', `badge--op-${(r.actionType || '').toLowerCase()}`]">{{ formatOpAction(r.actionType) }}</span></td>
            <td>{{ formatOpType(r.targetType) }}</td>
            <td><span class="text-mono">{{ r.targetId || '-' }}</span></td>
            <td style="max-width:300px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">{{ r.detail }}</td>
            <td class="text-nowrap">{{ r.createdAt ? new Date(r.createdAt).toLocaleString() : '' }}</td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state">暂无操作日志</div>

      <!-- Pagination -->
      <div v-if="opTotal > opPageSize" class="pagination">
        <button class="button button--small button--ghost" :disabled="opPage <= 1" @click="opPage--; loadOpLogs()">上一页</button>
        <span class="pagination__info">第 {{ opPage }} / {{ opTotalPages }} 页（共 {{ opTotal }} 条）</span>
        <button class="button button--small button--ghost" :disabled="opPage >= opTotalPages" @click="opPage++; loadOpLogs()">下一页</button>
      </div>
    </div>

    <!-- ══════════════ Login Logs ══════════════ -->
    <div v-if="activeTab === 'loginlog'" class="tab-content">
      <div class="section-header">
        <h3>登录日志</h3>
        <div class="header-actions">
          <input v-model="loginFilterUser" class="input input--sm" placeholder="用户名" @keyup.enter="searchLoginLogs" />
          <select v-model="loginFilterStatus" class="input input--sm" @change="searchLoginLogs">
            <option value="">全部状态</option>
            <option value="SUCCESS">成功</option>
            <option value="FAIL">失败</option>
          </select>
          <button class="button button--small button--ghost" @click="searchLoginLogs">搜索</button>
        </div>
      </div>

      <table class="data-table" v-if="loginLogs.length">
        <thead>
          <tr><th>用户名</th><th>IP</th><th>状态</th><th>消息</th><th>登录时间</th></tr>
        </thead>
        <tbody>
          <tr v-for="r in loginLogs" :key="r.id">
            <td>{{ r.username }}</td>
            <td><span class="text-mono">{{ r.ip }}</span></td>
            <td>
              <span :class="['badge', r.status === 'SUCCESS' ? 'badge--success' : 'badge--danger']">
                {{ r.status === 'SUCCESS' ? '成功' : '失败' }}
              </span>
            </td>
            <td>{{ r.message || '' }}</td>
            <td class="text-nowrap">{{ r.loginTime ? new Date(r.loginTime).toLocaleString() : '' }}</td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state">暂无登录日志</div>

      <!-- Pagination -->
      <div v-if="loginTotal > loginPageSize" class="pagination">
        <button class="button button--small button--ghost" :disabled="loginPage <= 1" @click="loginPage--; loadLoginLogs()">上一页</button>
        <span class="pagination__info">第 {{ loginPage }} / {{ loginTotalPages }} 页（共 {{ loginTotal }} 条）</span>
        <button class="button button--small button--ghost" :disabled="loginPage >= loginTotalPages" @click="loginPage++; loadLoginLogs()">下一页</button>
      </div>
    </div>

    <!-- ══════════════ Backup / Restore ══════════════ -->
    <div v-if="activeTab === 'backup'" class="tab-content">
      <div class="section-header">
        <h3>数据备份与恢复</h3>
      </div>

      <div class="backup-cards">
        <div class="backup-card">
          <h4>备份数据库</h4>
          <p>将当前数据库导出为 SQL 文件下载到本地，用于数据存档或迁移。</p>
          <button class="button button--primary" :disabled="backuping" @click="handleBackup">
            {{ backuping ? '备份中...' : '下载备份' }}
          </button>
        </div>

        <div class="backup-card">
          <h4>恢复数据库</h4>
          <p class="text-warning">⚠ 恢复操作将覆盖当前所有数据，请谨慎操作！</p>
          <div class="restore-row">
            <input ref="restoreFile" type="file" accept=".sql" class="input" style="flex:1" />
            <button class="button button--danger" :disabled="restoring" @click="handleRestore">
              {{ restoring ? '恢复中...' : '恢复数据' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.sys-settings { padding: 0; }

/* ── Sub-tabs ── */
.sub-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  padding: 4px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}
.sub-tabs__btn {
  flex: 1;
  padding: 10px 16px;
  border: none;
  border-radius: 10px;
  background: transparent;
  cursor: pointer;
  font-size: 0.95rem;
  font-weight: 500;
  color: #64748b;
  transition: all 0.2s;
}
.sub-tabs__btn--active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
.tab-content { min-height: 400px; }

/* ── Section header ── */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-header h3 { margin: 0; }
.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

/* ── Badges ── */
.badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
}
.badge--primary { background: #dbeafe; color: #1e40af; }
.badge--success { background: #dcfce7; color: #166534; }
.badge--danger { background: #fee2e2; color: #991b1b; }
.badge--muted { background: #f1f5f9; color: #94a3b8; }
.badge--insert { background: #dcfce7; color: #166534; }
.badge--update { background: #dbeafe; color: #1e40af; }
.badge--delete { background: #fee2e2; color: #991b1b; }
.badge--disable { background: #fef3c7; color: #92400e; }
.badge--enable { background: #f3e8ff; color: #6b21a8; }
.badge--import { background: #e0e7ff; color: #3730a3; }

/* ── Config list ── */
.config-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.config-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}
.config-label {
  width: 160px;
  flex-shrink: 0;
}
.config-label strong { display: block; font-size: 0.95rem; color: #334155; }
.config-key { font-size: 0.8rem; color: #94a3b8; font-family: monospace; }
.config-input { flex: 1; }
.config-input .input { width: 100%; }

/* ── Backup cards ── */
.backup-cards {
  display: flex;
  gap: 24px;
}
.backup-card {
  flex: 1;
  padding: 24px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}
.backup-card h4 { margin: 0 0 8px; color: #334155; }
.backup-card p { margin: 0 0 16px; color: #64748b; font-size: 0.9rem; }
.restore-row { display: flex; gap: 12px; align-items: center; }
.text-warning { color: #d97706 !important; font-weight: 500; }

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
.button--danger { background: #ef4444; color: #fff; border-color: #ef4444; }
.button--danger:hover { background: #dc2626; }
.button--ghost { background: transparent; color: #64748b; border-color: #e2e8f0; }
.button--ghost:hover { background: #f1f5f9; }
.button--danger-ghost { background: transparent; color: #ef4444; border-color: #e2e8f0; }
.button--danger-ghost:hover { background: #fef2f2; border-color: #fecaca; }
.button--small { padding: 6px 14px; font-size: 0.85rem; }
.button--xs { padding: 4px 10px; font-size: 0.8rem; border-radius: 6px; }
.button:disabled { opacity: 0.6; cursor: not-allowed; }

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
  min-width: 460px;
  max-width: 560px;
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
  width: 80px;
  font-weight: 500;
  color: #475569;
  flex-shrink: 0;
}
.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 400 !important;
  cursor: pointer;
  color: #334155 !important;
}
.modal-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  margin-top: 20px;
}

/* ── Pagination ── */
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding-top: 16px;
}
.pagination__info { font-size: 0.85rem; color: #64748b; }

/* ── Input ── */
.input {
  padding: 8px 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.95rem;
  outline: none;
  transition: border-color 0.15s;
  background: #fff;
}
.input:focus { border-color: #2563eb; box-shadow: 0 0 0 2px rgba(37,99,235,0.1); }
.input--sm { padding: 6px 10px; font-size: 0.85rem; }
select.input { cursor: pointer; }
textarea.input { font-family: inherit; resize: vertical; }

/* ── Utils ── */
.text-mono { font-family: monospace; font-size: 0.9rem; color: #64748b; }
.text-nowrap { white-space: nowrap; }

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
