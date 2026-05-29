<script setup>
import { ref, reactive, computed } from 'vue'
import { fetchStudent } from '../api/student'
import { fetchStudentArchive } from '../api/testStats'
import { fetchStudentTerms, fetchPersonalEvaluation, fetchWeakItems } from '../api/evaluation'

const message = reactive({ type: '', text: '' })
function showMessage(type, text) { message.type = type; message.text = text; setTimeout(() => { message.text = '' }, 3000) }

const stuNo = ref('')
const activeTab = ref('profile')
const loading = ref(false)

// Student detail
const student = ref(null)
const testRecords = ref([])

// Archive & scores
const archiveRecords = ref([])
const archiveTerms = ref([])
const selectedTerm = ref('')

// Evaluation
const evaluation = ref(null)
const weakItems = ref([])
const evalTerms = ref([])
const evalTerm = ref('')

async function loadStudent() {
  if (!stuNo.value.trim()) { showMessage('error', '请输入学号'); return }
  loading.value = true
  activeTab.value = 'profile'
  try {
    const res = await fetchStudent(stuNo.value.trim())
    student.value = res.data.student
    testRecords.value = res.data.testRecords || []
    showMessage('success', `已加载 ${student.value.stuName} 的信息`)
    // Pre-load archive and evaluation data
    loadArchive()
    loadEvaluation()
  } catch (e) {
    student.value = null
    testRecords.value = []
    showMessage('error', '未找到该学生，请检查学号')
  } finally {
    loading.value = false
  }
}

async function loadArchive() {
  try {
    const res = await fetchStudentArchive(stuNo.value.trim())
    const records = res.data || []
    archiveRecords.value = records
    const terms = [...new Set(records.map(r => r.test_term).filter(Boolean))]
    archiveTerms.value = terms
    if (terms.length && !selectedTerm.value) selectedTerm.value = terms[0]
  } catch { /* ignore */ }
}

async function loadEvaluation() {
  try {
    const res = await fetchStudentTerms({ stuNo: stuNo.value.trim() })
    const terms = res.data || []
    evalTerms.value = terms
    if (terms.length && !evalTerm.value) evalTerm.value = terms[0]
  } catch { /* ignore */ }
}

async function loadEvalDetail() {
  if (!evalTerm.value) return
  try {
    const [evalRes, weakRes] = await Promise.all([
      fetchPersonalEvaluation({ stuNo: stuNo.value.trim(), term: evalTerm.value }),
      fetchWeakItems({ stuNo: stuNo.value.trim(), term: evalTerm.value })
    ])
    evaluation.value = evalRes.data
    weakItems.value = weakRes.data || []
  } catch (e) {
    evaluation.value = null
    weakItems.value = []
  }
}

function getGradeColor(label) {
  const map = { '优秀': 'var(--c-good)', '良好': 'var(--c-fair)', '及格': 'var(--c-warn)', '不及格': 'var(--c-poor)' }
  return map[label] || '#64748b'
}
</script>

<template>
  <div class="student-portal">
    <p v-if="message.text" :class="['message', `message--${message.type}`]">{{ message.text }}</p>

    <!-- Search -->
    <div class="search-box">
      <input v-model="stuNo" class="input" placeholder="请输入学号查询" style="width:260px"
             @keyup.enter="loadStudent" />
      <button class="button button--primary" :disabled="loading" @click="loadStudent">
        {{ loading ? '查询中...' : '查询' }}
      </button>
    </div>

    <!-- No data -->
    <div v-if="!student" class="empty-state">
      请输入学号查询个人体质信息
    </div>

    <!-- Student content -->
    <template v-if="student">
      <div class="student-header">
        <h2>{{ student.stuName }}</h2>
        <span class="student-meta">{{ student.stuNo }} | {{ student.gender }} | {{ student.age }}岁</span>
        <span class="student-meta">{{ student.department }} / {{ student.className }}</span>
      </div>

      <!-- Sub-tabs -->
      <div class="sub-tabs">
        <button :class="['sub-tabs__btn', activeTab === 'profile' ? 'sub-tabs__btn--active' : '']"
                @click="activeTab = 'profile'">个人档案</button>
        <button :class="['sub-tabs__btn', activeTab === 'scores' ? 'sub-tabs__btn--active' : '']"
                @click="activeTab = 'scores'">历年成绩</button>
        <button :class="['sub-tabs__btn', activeTab === 'evaluation' ? 'sub-tabs__btn--active' : '']"
                @click="activeTab = 'evaluation'; loadEvalDetail()">体质评价与建议</button>
      </div>

      <!-- Profile tab -->
      <div v-if="activeTab === 'profile'" class="tab-content">
        <div class="info-grid">
          <div class="info-item"><label>学号</label><span>{{ student.stuNo }}</span></div>
          <div class="info-item"><label>姓名</label><span>{{ student.stuName }}</span></div>
          <div class="info-item"><label>性别</label><span>{{ student.gender }}</span></div>
          <div class="info-item"><label>年龄</label><span>{{ student.age }}</span></div>
          <div class="info-item"><label>班级</label><span>{{ student.className }}</span></div>
          <div class="info-item"><label>院系</label><span>{{ student.department }}</span></div>
          <div class="info-item"><label>联系方式</label><span>{{ student.phone || '-' }}</span></div>
          <div class="info-item"><label>入学时间</label><span>{{ student.enrollmentDate || '-' }}</span></div>
          <div class="info-item"><label>身高</label><span>{{ student.height || '-' }} cm</span></div>
          <div class="info-item"><label>体重</label><span>{{ student.weight || '-' }} kg</span></div>
        </div>

        <h3 style="margin:24px 0 12px">体测记录</h3>
        <table class="data-table" v-if="testRecords.length">
          <thead>
            <tr><th>学期</th><th>项目</th><th>测试值</th><th>得分</th><th>等级</th></tr>
          </thead>
          <tbody>
            <tr v-for="r in testRecords" :key="r.id">
              <td>{{ r.testTerm }}</td>
              <td>{{ r.itemName || r.itemCode }}</td>
              <td>{{ r.testValue }}</td>
              <td>{{ r.score }}</td>
              <td><span :style="{ color: getGradeColor(r.gradeLabel), fontWeight: 600 }">{{ r.gradeLabel }}</span></td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state">暂无体测记录</div>
      </div>

      <!-- Scores tab -->
      <div v-if="activeTab === 'scores'" class="tab-content">
        <div class="section-header">
          <h3>历年成绩</h3>
          <div class="header-actions" v-if="archiveTerms.length">
            <select v-model="selectedTerm" class="input input--sm" @change="loadArchive">
              <option v-for="t in archiveTerms" :key="t" :value="t">{{ t }}</option>
            </select>
          </div>
        </div>

        <table class="data-table" v-if="archiveRecords.length">
          <thead>
            <tr><th>学期</th><th>项目</th><th>测试值</th><th>得分</th><th>等级</th></tr>
          </thead>
          <tbody>
            <tr v-for="(r, i) in archiveRecords.filter(r => !selectedTerm || r.test_term === selectedTerm)" :key="i">
              <td>{{ r.test_term }}</td>
              <td>{{ r.item_name || r.itemCode }}</td>
              <td>{{ r.test_value }}</td>
              <td>{{ r.score }}</td>
              <td><span :style="{ color: getGradeColor(r.grade_label), fontWeight: 600 }">{{ r.grade_label }}</span></td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state">暂无成绩数据</div>

        <div v-if="archiveRecords.length" class="stats-summary">
          <div class="stat-chip">
            平均分：<strong>{{ (archiveRecords.filter(r => !selectedTerm || r.test_term === selectedTerm).reduce((s, r) => s + Number(r.score || 0), 0) / Math.max(1, archiveRecords.filter(r => !selectedTerm || r.test_term === selectedTerm).length)).toFixed(1) }}</strong>
          </div>
        </div>
      </div>

      <!-- Evaluation tab -->
      <div v-if="activeTab === 'evaluation'" class="tab-content">
        <div class="section-header">
          <h3>体质评价</h3>
          <div class="header-actions" v-if="evalTerms.length">
            <select v-model="evalTerm" class="input input--sm" @change="loadEvalDetail">
              <option v-for="t in evalTerms" :key="t" :value="t">{{ t }}</option>
            </select>
          </div>
        </div>

        <div v-if="evaluation" class="eval-card">
          <div class="eval-summary">{{ evaluation.summary || evaluation.evaluation || '暂无评价' }}</div>

          <h4>各项目表现</h4>
          <table class="data-table" v-if="evaluation.items && evaluation.items.length">
            <thead>
              <tr><th>项目</th><th>测试值</th><th>得分</th><th>等级</th></tr>
            </thead>
            <tbody>
              <tr v-for="(item, i) in evaluation.items" :key="i">
                <td>{{ item.itemName || item.item_code }}</td>
                <td>{{ item.testValue || item.test_value }}</td>
                <td>{{ item.score }}</td>
                <td><span :style="{ color: getGradeColor(item.gradeLabel || item.grade_label), fontWeight: 600 }">{{ item.gradeLabel || item.grade_label }}</span></td>
              </tr>
            </tbody>
          </table>
        </div>

        <h4 v-if="weakItems.length" style="margin-top:20px">薄弱项与锻炼建议</h4>
        <div v-for="(item, i) in weakItems" :key="i" class="advice-card">
          <div class="advice-header">
            <strong>{{ item.itemName || item.item_code }}</strong>
            <span class="badge badge--danger">得分: {{ item.score }}</span>
          </div>
          <p class="advice-text">{{ item.advice || item.suggestion || '暂无建议' }}</p>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.student-portal { padding: 0; }

.search-box {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 20px;
  padding: 16px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}

.student-header {
  margin-bottom: 16px;
}
.student-header h2 { margin: 0 0 4px; font-size: 1.3rem; }
.student-meta { color: #64748b; font-size: 0.9rem; margin-right: 16px; }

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
.tab-content { min-height: 300px; }

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}
.info-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 14px;
  background: rgba(255,255,255,0.6);
  border-radius: 8px;
  border: 1px solid rgba(22,50,79,0.04);
}
.info-item label { font-weight: 500; color: #64748b; min-width: 70px; font-size: 0.9rem; }
.info-item span { color: #1e293b; }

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
.data-table td { padding: 10px 12px; border-bottom: 1px solid #f1f5f9; }
.data-table tbody tr:hover { background: #f8fafc; }

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.section-header h3 { margin: 0; }
.header-actions { display: flex; gap: 8px; align-items: center; }

.stats-summary {
  margin-top: 16px;
  padding: 12px 16px;
  background: #f0fdf4;
  border-radius: 8px;
  color: #166534;
}

.eval-card {
  padding: 20px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}
.eval-summary {
  font-size: 1rem;
  line-height: 1.7;
  color: #334155;
  margin-bottom: 16px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
  white-space: pre-wrap;
}

.advice-card {
  padding: 14px 18px;
  margin-bottom: 10px;
  background: rgba(255,255,255,0.6);
  border-radius: 10px;
  border: 1px solid rgba(239,68,68,0.1);
  border-left: 3px solid #ef4444;
}
.advice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.advice-text { margin: 0; color: #475569; font-size: 0.9rem; line-height: 1.6; }

.badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
}
.badge--danger { background: #fee2e2; color: #991b1b; }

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
  gap: 6px;
}
.button--primary { background: #2563eb; color: #fff; border-color: #2563eb; }
.button--primary:hover { background: #1d4ed8; }
.button:disabled { opacity: 0.6; cursor: not-allowed; }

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

.message {
  padding: 10px 16px;
  border-radius: 8px;
  margin-bottom: 12px;
  font-size: 0.9rem;
}
.message--success { background: #f0fdf4; color: #16a34a; border: 1px solid #bbf7d0; }
.message--error { background: #fef2f2; color: #dc2626; border: 1px solid #fecaca; }

.empty-state { text-align: center; padding: 60px 20px; color: #94a3b8; font-size: 1rem; }

:root {
  --c-good: #16a34a;
  --c-fair: #2563eb;
  --c-warn: #d97706;
  --c-poor: #dc2626;
}
</style>
