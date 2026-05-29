<script setup>
import { ref, reactive, computed } from 'vue'
import { fetchEntryData, batchSaveScores } from '../api/testScore'
import { fetchClasses as fetchStuClasses } from '../api/student'
import TestScoreHistory from './TestScoreHistory.vue'
import OperationLogDialog from './OperationLogDialog.vue'

// Term & class selection
const testTerm = ref('2026年春')
const className = ref('')
const classOptions = ref([])
const loading = ref(false)
const saving = ref(false)

// Entry data
const students = ref([])
const items = ref([])
const scores = reactive({}) // key: "stuNo_itemCode" -> { id, testValue, score, gradeLabel, status }
const standards = reactive({}) // key: "itemCode" -> [{ gender, minValue, maxValue, score, gradeLabel }]

// Modified tracking
const modifiedKeys = reactive(new Set())

// Sub-views
const showHistory = ref(false)
const showLogs = ref(false)

// Load class options on mount
fetchStuClasses().then(res => {
  classOptions.value = res.data || []
}).catch(() => {})

async function handleLoad() {
  if (!testTerm.value || !className.value) {
    alert('请选择学期和班级')
    return
  }
  loading.value = true
  try {
    const res = await fetchEntryData(testTerm.value, className.value)
    const data = res.data || {}
    students.value = data.students || []
    items.value = data.items || []
    // Clear and populate scores
    Object.keys(scores).forEach(k => delete scores[k])
    if (data.scores) {
      Object.assign(scores, data.scores)
    }
    // Clear and populate standards
    Object.keys(standards).forEach(k => delete standards[k])
    if (data.standards) {
      Object.assign(standards, data.standards)
    }
    modifiedKeys.clear()
  } catch (err) {
    alert('加载失败: ' + err.message)
  } finally {
    loading.value = false
  }
}

function getScoreKey(stuNo, itemCode) {
  return stuNo + '_' + itemCode
}

function getScoreValue(stuNo, itemCode) {
  const key = getScoreKey(stuNo, itemCode)
  const s = scores[key]
  return s ? s.testValue : null
}

function getCalculatedScore(stuNo, itemCode, testValue) {
  if (testValue === null || testValue === undefined || testValue === '') return null
  const item = items.value.find(i => i.itemCode === itemCode)
  if (!item) return null
  const student = students.value.find(s => s.stuNo === stuNo)
  if (!student) return null
  const gender = student.gender
  const stdList = standards[itemCode] || []
  // Find matching standard for this gender
  const matching = stdList.find(s => {
    if (s.gender !== gender) return false
    if (s.minValue === null || s.maxValue === null) return false
    const val = Number(testValue)
    return val >= s.minValue && val < s.maxValue
  })
  if (matching) {
    return { score: matching.score, gradeLabel: matching.gradeLabel }
  }
  return { score: 0, gradeLabel: '' }
}

function handleValueChange(stuNo, itemCode, event) {
  const val = event.target.value
  const key = getScoreKey(stuNo, itemCode)
  const numVal = val === '' ? null : Number(val)

  // Update local scores
  if (!scores[key]) {
    scores[key] = { id: null, testValue: null, score: null, gradeLabel: '', status: 1, remark: '' }
  }
  scores[key].testValue = numVal

  // Calculate score
  const calculated = getCalculatedScore(stuNo, itemCode, numVal)
  if (calculated) {
    scores[key].score = calculated.score
    scores[key].gradeLabel = calculated.gradeLabel
  }

  modifiedKeys.add(key)
}

function getStatus(stuNo, itemCode) {
  const key = getScoreKey(stuNo, itemCode)
  const s = scores[key]
  return s ? s.status : null
}

function isItemApplicable(item, student) {
  if (item.gender === '通用') return true
  return item.gender === student.gender
}

async function handleSave() {
  if (modifiedKeys.size === 0) {
    alert('没有修改需要保存')
    return
  }
  saving.value = true
  try {
    const scoreList = []
    for (const key of modifiedKeys) {
      const s = scores[key]
      if (!s) continue
      const parts = key.split('_')
      const stuNo = parts[0]
      const itemCode = parts.slice(1).join('_')
      scoreList.push({
        stuNo,
        itemCode,
        testValue: s.testValue,
        remark: s.remark || ''
      })
    }
    await batchSaveScores({
      testTerm: testTerm.value,
      scores: scoreList
    })
    modifiedKeys.clear()
    // Reload to get fresh data with server-calculated scores
    await handleLoad()
    alert('保存成功')
  } catch (err) {
    alert('保存失败: ' + err.message)
  } finally {
    saving.value = false
  }
}

async function handleLoadClasses() {
  try {
    const res = await fetchStuClasses()
    classOptions.value = res.data || []
  } catch {}
}

// Utility to format score display
function formatScore(student, item) {
  const key = getScoreKey(student.stuNo, item.itemCode)
  const s = scores[key]
  if (!s || s.testValue === null) return ''
  const calc = getCalculatedScore(student.stuNo, item.itemCode, s.testValue)
  if (!calc) return ''
  return `${calc.score}分/${calc.gradeLabel}`
}

function isVoid(student, item) {
  const key = getScoreKey(student.stuNo, item.itemCode)
  const s = scores[key]
  return s && s.status === 0
}
</script>

<template>
  <section class="panel">
    <div class="panel__header">
      <div>
        <p class="eyebrow">体测成绩录入</p>
        <h2>成绩录入</h2>
      </div>
      <div style="display:flex;gap:8px">
        <button class="button button--ghost button--small" @click="showHistory = true">查询历史</button>
        <button class="button button--ghost button--small" @click="showLogs = true">操作日志</button>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="search-bar" style="display:flex;gap:10px;align-items:center;margin-bottom:16px;flex-wrap:wrap">
      <label class="field" style="flex-direction:row;align-items:center;gap:6px;width:auto">
        <span style="white-space:nowrap">学期：</span>
        <input v-model="testTerm" class="input" style="width:140px" placeholder="如 2026年春" />
      </label>
      <label class="field" style="flex-direction:row;align-items:center;gap:6px;width:auto">
        <span style="white-space:nowrap">班级：</span>
        <select v-model="className" class="input" style="width:160px">
          <option value="">请选择</option>
          <option v-for="c in classOptions" :key="c" :value="c">{{ c }}</option>
        </select>
      </label>
      <button class="button button--primary button--small" :disabled="loading" @click="handleLoad">
        {{ loading ? '加载中...' : '加载' }}
      </button>
      <button class="button button--ghost button--small" @click="handleLoadClasses">刷新班级</button>
      <button class="button button--primary button--small" style="margin-left:auto" :disabled="saving || modifiedKeys.size === 0" @click="handleSave">
        {{ saving ? '保存中...' : `保存 (${modifiedKeys.size})` }}
      </button>
    </div>

    <!-- Entry grid -->
    <div v-if="loading" class="empty-state">加载中...</div>
    <div v-else-if="!students.length" class="empty-state">请选择学期和班级后点击"加载"</div>
    <div v-else class="table-wrap">
      <table class="table">
        <thead>
          <tr>
            <th style="width:60px">学号</th>
            <th style="width:70px">姓名</th>
            <th style="width:40px">性别</th>
            <th v-for="item in items" :key="item.itemCode" style="min-width:100px">
              {{ item.itemName }}<br><small style="color:#94a3b8">{{ item.unit || item.itemCode }}</small>
            </th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="student in students" :key="student.stuNo">
            <td>{{ student.stuNo }}</td>
            <td><strong>{{ student.stuName }}</strong></td>
            <td>{{ student.gender }}</td>
            <td v-for="item in items" :key="item.itemCode">
              <template v-if="isItemApplicable(item, student)">
                <div :class="{ 'void-cell': isVoid(student, item) }">
                  <input
                    type="number"
                    step="0.1"
                    class="input score-input"
                    :value="getScoreValue(student.stuNo, item.itemCode)"
                    @input="handleValueChange(student.stuNo, item.itemCode, $event)"
                    :disabled="isVoid(student, item)"
                  />
                  <small class="score-badge">{{ formatScore(student, item) }}</small>
                </div>
              </template>
              <span v-else style="color:#cbd5e1;font-size:0.8rem">—</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>

  <!-- History dialog -->
  <TestScoreHistory v-if="showHistory" @close="showHistory = false" />

  <!-- Operation log dialog -->
  <OperationLogDialog v-if="showLogs" @close="showLogs = false" />
</template>

<style scoped>
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}
.score-input {
  width: 90px;
  padding: 6px 8px;
  text-align: center;
}
.score-badge {
  display: block;
  text-align: center;
  color: #0f766e;
  font-size: 0.7rem;
  margin-top: 2px;
}
.void-cell {
  opacity: 0.5;
  text-decoration: line-through;
}
.field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  color: #334155;
  font-size: 0.95rem;
}
</style>
