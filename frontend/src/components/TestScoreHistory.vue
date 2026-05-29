<script setup>
import { ref, onMounted, computed } from 'vue'
import { fetchScoreHistory, fetchScore, updateScore, toggleScoreStatus, fetchTerms } from '../api/testScore'
import { fetchClasses } from '../api/student'

const emit = defineEmits(['close'])

const records = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

// Filters
const filterTerm = ref('')
const filterClass = ref('')
const filterStuNo = ref('')
const filterItemCode = ref('')
const terms = ref([])
const classes = ref([])

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

// Edit state
const editingRow = ref(null)
const editValue = ref(null)
const submitting = ref(false)

onMounted(() => {
  loadHistory()
  fetchTerms().then(res => { terms.value = res.data || [] }).catch(() => {})
  fetchClasses().then(res => { classes.value = res.data || [] }).catch(() => {})
})

async function loadHistory() {
  loading.value = true
  try {
    const res = await fetchScoreHistory({
      page: page.value,
      pageSize: pageSize.value,
      term: filterTerm.value,
      className: filterClass.value,
      stuNo: filterStuNo.value,
      itemCode: filterItemCode.value
    })
    records.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  loadHistory()
}

function handleReset() {
  filterTerm.value = ''
  filterClass.value = ''
  filterStuNo.value = ''
  filterItemCode.value = ''
  page.value = 1
  loadHistory()
}

function goToPage(p) {
  if (p < 1 || p > totalPages.value) return
  page.value = p
  loadHistory()
}

function startEdit(record) {
  editingRow.value = record.id
  editValue.value = record.testValue
}

function cancelEdit() {
  editingRow.value = null
  editValue.value = null
}

async function confirmEdit(record) {
  submitting.value = true
  try {
    await updateScore(record.id, { testValue: editValue.value })
    editingRow.value = null
    editValue.value = null
    loadHistory()
  } catch (err) {
    alert('修改失败: ' + err.message)
  } finally {
    submitting.value = false
  }
}

async function handleToggleStatus(record) {
  const newStatus = record.status === 1 ? 0 : 1
  const msg = newStatus === 0 ? '确认作废该条成绩？' : '确认恢复该条成绩？'
  if (!window.confirm(msg)) return
  try {
    await toggleScoreStatus(record.id, newStatus)
    loadHistory()
  } catch (err) {
    alert('操作失败: ' + err.message)
  }
}
</script>

<template>
  <div class="modal-overlay" @click.self="emit('close')">
    <div class="modal modal--wide">
      <div class="modal__header">
        <h2>成绩历史查询</h2>
        <button class="button button--ghost" @click="emit('close')">✕</button>
      </div>

      <!-- Filters -->
      <div class="filter-bar">
        <select v-model="filterTerm" class="input" style="width:130px">
          <option value="">全部学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="filterClass" class="input" style="width:130px">
          <option value="">全部班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <input v-model="filterStuNo" class="input" style="width:120px" placeholder="学号" />
        <input v-model="filterItemCode" class="input" style="width:120px" placeholder="项目编码" />
        <button class="button button--primary button--small" @click="handleSearch">搜索</button>
        <button class="button button--ghost button--small" @click="handleReset">重置</button>
      </div>

      <!-- Table -->
      <div v-if="loading" class="empty-state">加载中...</div>
      <div v-else-if="!records.length" class="empty-state">暂无数据</div>
      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>学号</th>
              <th>项目</th>
              <th>测试值</th>
              <th>得分</th>
              <th>等级</th>
              <th>状态</th>
              <th>录入人</th>
              <th>录入时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in records" :key="r.id">
              <td>{{ r.stuNo }}</td>
              <td>{{ r.itemCode }}</td>
              <td>
                <template v-if="editingRow === r.id">
                  <input v-model.number="editValue" class="input" type="number" step="0.1" style="width:80px" />
                  <button class="button button--primary button--small" :disabled="submitting" @click="confirmEdit(r)">确定</button>
                  <button class="button button--ghost button--small" @click="cancelEdit">取消</button>
                </template>
                <template v-else>
                  {{ r.testValue }}
                </template>
              </td>
              <td>{{ r.score }}</td>
              <td>{{ r.gradeLabel }}</td>
              <td>
                <span :style="{ color: r.status === 1 ? '#22c55e' : '#ef4444' }">
                  {{ r.status === 1 ? '正常' : '作废' }}
                </span>
              </td>
              <td>{{ r.operator }}</td>
              <td>{{ r.createdAt ? new Date(r.createdAt).toLocaleString() : '' }}</td>
              <td class="actions">
                <button v-if="editingRow !== r.id" class="button button--small button--ghost" @click="startEdit(r)">修改</button>
                <button class="button button--small" :class="r.status === 1 ? 'button--danger' : 'button--ghost'" @click="handleToggleStatus(r)">
                  {{ r.status === 1 ? '作废' : '恢复' }}
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="pagination" style="justify-content:center;padding-top:16px">
        <button class="button button--small button--ghost" :disabled="page <= 1" @click="goToPage(page - 1)">上一页</button>
        <span class="pagination__info">第 {{ page }} / {{ totalPages }} 页</span>
        <button class="button button--small button--ghost" :disabled="page >= totalPages" @click="goToPage(page + 1)">下一页</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.modal--wide {
  background: #fff;
  border-radius: 16px;
  padding: 28px;
  min-width: 800px;
  max-width: 960px;
  max-height: 90vh;
  overflow-y: auto;
}
.modal__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.filter-bar {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.pagination {
  display: flex;
  align-items: center;
  gap: 12px;
}
.pagination__info {
  font-size: 0.85rem;
  color: #64748b;
}
.actions {
  display: flex;
  gap: 6px;
}
</style>
