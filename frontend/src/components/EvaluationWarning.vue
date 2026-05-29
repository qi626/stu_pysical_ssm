<script setup>
import { ref, reactive, onMounted } from 'vue'
import {
  fetchOverview, fetchFailing, fetchWeakItems, fetchStudentTerms,
  fetchPersonalEvaluation, fetchEvalTerms, fetchEvalClasses
} from '../api/evaluation'

// ── Sub-tab state ──
const activeTab = ref('overview')

// ── Filter data ──
const terms = ref([])
const classes = ref([])

onMounted(async () => {
  try {
    const [tRes, cRes] = await Promise.all([fetchEvalTerms(), fetchEvalClasses()])
    terms.value = tRes.data || []
    classes.value = cRes.data || []
  } catch { /* ignore */ }
})

// ── Tab 1: 预警总览 ──
const overviewTerm = ref(''); const overviewClass = ref('')
const overview = ref(null)
const overviewLoading = ref(false)

async function loadOverview() {
  if (!overviewTerm.value || !overviewClass.value) return
  overviewLoading.value = true
  try {
    const res = await fetchOverview({ term: overviewTerm.value, className: overviewClass.value })
    overview.value = res.data
  } catch { /* ignore */ }
  finally { overviewLoading.value = false }
}

// ── Tab 2: 不及格预警 ──
const failTerm = ref(''); const failClass = ref('')
const failList = ref([])
const failLoading = ref(false)

async function loadFailing() {
  if (!failTerm.value || !failClass.value) return
  failLoading.value = true
  try {
    const res = await fetchFailing({ term: failTerm.value, className: failClass.value })
    failList.value = res.data || []
  } catch { /* ignore */ }
  finally { failLoading.value = false }
}

// ── Tab 3: 薄弱项分析 ──
const weakStuNo = ref(''); const weakTerm = ref('')
const weakStudentTerms = ref([])
const weakItems = ref([])
const weakLoading = ref(false)
const weakSearched = ref(false)

async function loadWeakStudentTerms() {
  if (!weakStuNo.value) return
  try {
    const res = await fetchStudentTerms({ stuNo: weakStuNo.value })
    weakStudentTerms.value = res.data || []
    if (weakStudentTerms.value.length && !weakTerm.value) {
      weakTerm.value = weakStudentTerms.value[0]
    }
    if (weakTerm.value) loadWeakItems()
  } catch { weakStudentTerms.value = [] }
}

async function loadWeakItems() {
  if (!weakStuNo.value || !weakTerm.value) return
  weakLoading.value = true
  weakSearched.value = true
  try {
    const res = await fetchWeakItems({ stuNo: weakStuNo.value, term: weakTerm.value })
    weakItems.value = res.data || []
  } catch { weakItems.value = [] }
  finally { weakLoading.value = false }
}

function searchWeakItems() {
  loadWeakStudentTerms()
}

// ── Tab 4: 个人评价 ──
const evalStuNo = ref(''); const evalTerm = ref('')
const evalStudentTerms = ref([])
const evaluation = ref(null)
const evalLoading = ref(false)
const evalSearched = ref(false)

async function loadEvalStudentTerms() {
  if (!evalStuNo.value) return
  try {
    const res = await fetchStudentTerms({ stuNo: evalStuNo.value })
    evalStudentTerms.value = res.data || []
    if (evalStudentTerms.value.length && !evalTerm.value) {
      evalTerm.value = evalStudentTerms.value[0]
    }
    if (evalTerm.value) loadEvaluation()
  } catch { evalStudentTerms.value = [] }
}

async function loadEvaluation() {
  if (!evalStuNo.value || !evalTerm.value) return
  evalLoading.value = true
  evalSearched.value = true
  try {
    const res = await fetchPersonalEvaluation({ stuNo: evalStuNo.value, term: evalTerm.value })
    evaluation.value = res.data
  } catch { evaluation.value = null }
  finally { evalLoading.value = false }
}

function searchEvaluation() {
  loadEvalStudentTerms()
}

// ── Helpers ──
const gradeColors = { '优秀': '#22c55e', '良好': '#3b82f6', '及格': '#f59e0b', '不及格': '#ef4444' }

function statusBadge(status) {
  const map = {
    safe: { text: '良好', cls: 'badge badge--safe' },
    normal: { text: '正常', cls: 'badge badge--normal' },
    warning: { text: '关注', cls: 'badge badge--warning' },
    danger: { text: '预警', cls: 'badge badge--danger' }
  }
  return map[status] || map.normal
}

function scoreColor(score) {
  if (score >= 85) return '#22c55e'
  if (score >= 70) return '#3b82f6'
  if (score >= 60) return '#f59e0b'
  return '#ef4444'
}
</script>

<template>
  <div class="eval-warning">
    <!-- Sub-tab bar -->
    <div class="ew-tabs">
      <button v-for="tab in [
        { key: 'overview', label: '预警总览' },
        { key: 'failing', label: '不及格预警' },
        { key: 'weakness', label: '薄弱项分析' },
        { key: 'evaluation', label: '个人评价' }
      ]" :key="tab.key"
        :class="['ew-tabs__btn', activeTab === tab.key ? 'ew-tabs__btn--active' : '']"
        @click="activeTab = tab.key">
        {{ tab.label }}
      </button>
    </div>

    <!-- ========== Tab 1: 预警总览 ========== -->
    <div v-show="activeTab === 'overview'" class="ew-panel">
      <div class="ew-filters">
        <select v-model="overviewTerm" class="input" style="width:160px">
          <option value="">选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="overviewClass" class="input" style="width:160px">
          <option value="">选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small"
          :disabled="!overviewTerm || !overviewClass || overviewLoading"
          @click="loadOverview">
          {{ overviewLoading ? '加载中...' : '查询' }}
        </button>
      </div>

      <!-- Metric cards -->
      <div v-if="overview" class="ew-metrics">
        <div class="ew-metric" style="border-left-color:#3b82f6">
          <span class="ew-metric__label">总人数</span>
          <span class="ew-metric__value" style="color:#3b82f6">{{ overview.totalStudents }}</span>
        </div>
        <div class="ew-metric" style="border-left-color:#ef4444">
          <span class="ew-metric__label">不及格人数</span>
          <span class="ew-metric__value" style="color:#ef4444">{{ overview.failingStudents }}</span>
        </div>
        <div class="ew-metric" :style="{ borderLeftColor: overview.failingRate > 30 ? '#ef4444' : '#f59e0b' }">
          <span class="ew-metric__label">不及格率</span>
          <span class="ew-metric__value" :style="{ color: overview.failingRate > 30 ? '#ef4444' : '#f59e0b' }">
            {{ overview.failingRate }}%
          </span>
        </div>
        <div class="ew-metric" style="border-left-color:#8b5cf6">
          <span class="ew-metric__label">需重点关注</span>
          <span class="ew-metric__value" style="color:#8b5cf6">{{ overview.attentionCount }} 人</span>
        </div>
        <div class="ew-metric" :style="{ borderLeftColor: overview.passRate >= 80 ? '#22c55e' : '#ef4444' }">
          <span class="ew-metric__label">合格率</span>
          <span class="ew-metric__value" :style="{ color: overview.passRate >= 80 ? '#22c55e' : '#ef4444' }">
            {{ overview.passRate }}%
          </span>
        </div>
        <div class="ew-metric" style="border-left-color:#06b6d4">
          <span class="ew-metric__label">薄弱项总数</span>
          <span class="ew-metric__value" style="color:#06b6d4">{{ overview.weakItemCount }}</span>
        </div>
      </div>

      <!-- Student status list -->
      <div v-if="overview && overview.students && overview.students.length" class="ew-section">
        <h3 class="ew-section__title">学生预警状态</h3>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>学号</th><th>姓名</th><th>班级</th><th>平均分</th><th>不及格项</th><th>状态</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="s in overview.students" :key="s.stuNo"
                :class="{ 'tr--danger': s.status === 'danger', 'tr--warning': s.status === 'warning' }">
                <td>{{ s.stuNo }}</td>
                <td><strong>{{ s.stuName }}</strong></td>
                <td>{{ s.className }}</td>
                <td :style="{ color: scoreColor(s.avgScore), fontWeight: 600 }">{{ s.avgScore }}</td>
                <td>{{ s.failCount }} / {{ s.itemCount }}</td>
                <td>
                  <span :class="statusBadge(s.status).cls">{{ statusBadge(s.status).text }}</span>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
      <p v-else-if="overview && !overview.students?.length" class="empty-state">该条件下暂无数据</p>
    </div>

    <!-- ========== Tab 2: 不及格预警 ========== -->
    <div v-show="activeTab === 'failing'" class="ew-panel">
      <div class="ew-filters">
        <select v-model="failTerm" class="input" style="width:160px">
          <option value="">选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="failClass" class="input" style="width:160px">
          <option value="">选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small"
          :disabled="!failTerm || !failClass || failLoading"
          @click="loadFailing">
          {{ failLoading ? '加载中...' : '查询' }}
        </button>
      </div>

      <div v-if="failList.length" class="table-wrap">
        <table class="table table--failing">
          <thead>
            <tr>
              <th>学号</th><th>姓名</th><th>班级</th><th>项目</th><th>测试值</th><th>得分</th><th>等级</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, i) in failList" :key="i" class="tr--fail-row">
              <td>{{ row.stu_no }}</td>
              <td><strong>{{ row.stu_name }}</strong></td>
              <td>{{ row.class_name }}</td>
              <td>{{ row.item_name }}</td>
              <td>{{ row.test_value ?? '-' }}</td>
              <td class="td--fail-score">{{ row.score }}</td>
              <td><span class="badge badge--fail">{{ row.grade_label }}</span></td>
            </tr>
          </tbody>
        </table>
        <p class="ew-note">共 {{ failList.length }} 条不及格记录</p>
      </div>
      <p v-else-if="!failLoading" class="empty-state">请选择学期和班级后点击查询</p>
    </div>

    <!-- ========== Tab 3: 薄弱项分析 ========== -->
    <div v-show="activeTab === 'weakness'" class="ew-panel">
      <div class="ew-filters">
        <input v-model="weakStuNo" class="input" placeholder="输入学号" style="width:160px"
          @keyup.enter="searchWeakItems" />
        <select v-if="weakStudentTerms.length" v-model="weakTerm" class="input" style="width:160px"
          @change="loadWeakItems">
          <option v-for="t in weakStudentTerms" :key="t" :value="t">{{ t }}</option>
        </select>
        <button class="button button--primary button--small"
          :disabled="!weakStuNo || weakLoading"
          @click="searchWeakItems">
          {{ weakLoading ? '加载中...' : '查询' }}
        </button>
      </div>

      <div v-if="weakItems.length" class="ew-section">
        <h3 class="ew-section__title">
          学号 {{ weakStuNo }} - {{ weakTerm }}
          <span v-if="weakItems.some(i => i.weakness === '薄弱')" class="badge badge--danger ml-2">存在薄弱项</span>
        </h3>
        <div class="ew-item-list">
          <div v-for="(item, i) in weakItems" :key="i"
            :class="['ew-item-card', item.weakness === '薄弱' ? 'ew-item-card--weak' : '']">
            <div class="ew-item__header">
              <span class="ew-item__name">{{ item.item_name }}</span>
              <span class="ew-item__score" :style="{ color: scoreColor(item.score) }">
                {{ item.score }} 分
              </span>
              <span v-if="item.weakness === '薄弱'" class="badge badge--danger">薄弱</span>
              <span v-else class="badge" :style="{ background: gradeColors[item.grade_label] || '#94a3b8' }">
                {{ item.grade_label }}
              </span>
            </div>
            <div class="ew-item__bar-track">
              <div class="ew-item__bar-fill" :style="{ width: Math.min(item.score, 100) + '%', background: scoreColor(item.score) }"></div>
            </div>
            <div class="ew-item__detail">
              <span>测试值：{{ item.test_value ?? '-' }} {{ item.unit || '' }}</span>
              <span v-if="item.gap > 0" class="ew-item__gap">距及格差 {{ item.gap }} 分</span>
            </div>
          </div>
        </div>
      </div>
      <p v-else-if="weakSearched && !weakLoading" class="empty-state">未找到该学生的体测数据</p>
    </div>

    <!-- ========== Tab 4: 个人评价 ========== -->
    <div v-show="activeTab === 'evaluation'" class="ew-panel">
      <div class="ew-filters">
        <input v-model="evalStuNo" class="input" placeholder="输入学号" style="width:160px"
          @keyup.enter="searchEvaluation" />
        <select v-if="evalStudentTerms.length" v-model="evalTerm" class="input" style="width:160px"
          @change="loadEvaluation">
          <option v-for="t in evalStudentTerms" :key="t" :value="t">{{ t }}</option>
        </select>
        <button class="button button--primary button--small"
          :disabled="!evalStuNo || evalLoading"
          @click="searchEvaluation">
          {{ evalLoading ? '加载中...' : '查询' }}
        </button>
      </div>

      <div v-if="evaluation && evaluation.found" class="ew-section">
        <!-- Evaluation card -->
        <div class="ew-eval-card">
          <div class="ew-eval__header">
            <div class="ew-eval__student">
              <h3>{{ evaluation.stuName }}</h3>
              <span class="ew-eval__meta">{{ evaluation.stuNo }} | {{ evaluation.testTerm }}</span>
            </div>
            <div class="ew-eval__grade" :style="{ color: gradeColors[evaluation.gradeLabel] || '#64748b' }">
              {{ evaluation.gradeLabel }}
              <small>平均分 {{ evaluation.avgScore }}</small>
            </div>
          </div>
          <div class="ew-eval__body">
            <div class="ew-eval__text">{{ evaluation.evaluation }}</div>
          </div>
        </div>

        <!-- Overall advice -->
        <div v-if="evaluation.overallAdvice" class="ew-advice-card">
          <h4>📋 综合建议</h4>
          <p>{{ evaluation.overallAdvice }}</p>
        </div>

        <!-- Item details with advice -->
        <h4 class="ew-subtitle">各项目评价与建议</h4>
        <div class="ew-item-list">
          <div v-for="(item, i) in evaluation.items" :key="i"
            :class="['ew-item-card', item.grade_label === '不及格' ? 'ew-item-card--weak' : '']">
            <div class="ew-item__header">
              <span class="ew-item__name">{{ item.item_name }}</span>
              <span class="ew-item__score" :style="{ color: scoreColor(item.score) }">
                {{ item.score }} 分
              </span>
              <span class="badge" :style="{ background: gradeColors[item.grade_label] || '#94a3b8' }">
                {{ item.grade_label }}
              </span>
            </div>
            <div class="ew-item__bar-track">
              <div class="ew-item__bar-fill" :style="{ width: Math.min(item.score, 100) + '%', background: scoreColor(item.score) }"></div>
            </div>
            <div class="ew-item__advice" v-if="item.advice">
              💡 {{ item.advice }}
            </div>
          </div>
        </div>
      </div>

      <div v-else-if="evaluation && !evaluation.found" class="empty-state">
        {{ evaluation.message || '未找到数据' }}
      </div>
      <p v-else-if="evalSearched && !evalLoading" class="empty-state">请输入学号查询个人评价</p>
    </div>
  </div>
</template>

<style scoped>
.eval-warning {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.ew-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  padding: 4px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}

.ew-tabs__btn {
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

.ew-tabs__btn--active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.ew-panel {
  background: rgba(255,255,255,0.7);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(22,50,79,0.06);
  backdrop-filter: blur(12px);
}

.ew-filters {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.ew-section {
  margin-top: 20px;
}

.ew-section__title {
  font-size: 1.05rem;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 12px;
}

/* Metrics grid */
.ew-metrics {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
}

.ew-metric {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 12px;
  background: #fff;
  border-radius: 12px;
  border-left: 4px solid #3b82f6;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.ew-metric__label {
  font-size: 0.85rem;
  color: #64748b;
  margin-bottom: 6px;
}

.ew-metric__value {
  font-size: 1.4rem;
  font-weight: 700;
}

/* Status badges */
.badge {
  display: inline-block;
  padding: 2px 10px;
  font-size: 0.78rem;
  font-weight: 600;
  border-radius: 20px;
  color: #fff;
  background: #94a3b8;
}

.badge--safe { background: #22c55e; }
.badge--normal { background: #3b82f6; }
.badge--warning { background: #f59e0b; }
.badge--danger { background: #ef4444; }
.badge--fail { background: #ef4444; }

.ml-2 { margin-left: 8px; }

/* Warning row colors */
.tr--danger { background: rgba(239,68,68,0.06); }
.tr--warning { background: rgba(245,158,11,0.06); }
.tr--fail-row { background: rgba(239,68,68,0.05); }
.tr--fail-row:hover { background: rgba(239,68,68,0.1) !important; }

.td--fail-score {
  color: #ef4444;
  font-weight: 700;
  font-size: 1.05rem;
}

/* Item cards */
.ew-item-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.ew-item-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e2e8f0;
  transition: box-shadow 0.2s;
}

.ew-item-card:hover {
  box-shadow: 0 2px 8px rgba(0,0,0,0.06);
}

.ew-item-card--weak {
  border-left: 4px solid #ef4444;
  background: rgba(239,68,68,0.03);
}

.ew-item__header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.ew-item__name {
  font-weight: 600;
  font-size: 0.95rem;
  color: #1e293b;
  min-width: 100px;
}

.ew-item__score {
  font-weight: 700;
  font-size: 1.1rem;
}

.ew-item__bar-track {
  height: 6px;
  background: #f1f5f9;
  border-radius: 3px;
  margin-bottom: 8px;
  overflow: hidden;
}

.ew-item__bar-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.6s ease;
}

.ew-item__detail {
  display: flex;
  gap: 16px;
  font-size: 0.85rem;
  color: #64748b;
}

.ew-item__gap {
  color: #ef4444;
  font-weight: 600;
}

.ew-item__advice {
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px dashed #e2e8f0;
  font-size: 0.88rem;
  color: #475569;
  line-height: 1.6;
}

/* Evaluation card */
.ew-eval-card {
  background: linear-gradient(135deg, #f8fafc 0%, #fff 100%);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid #e2e8f0;
  margin-bottom: 16px;
}

.ew-eval__header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e2e8f0;
}

.ew-eval__student h3 {
  margin: 0;
  font-size: 1.2rem;
  color: #1e293b;
}

.ew-eval__meta {
  font-size: 0.85rem;
  color: #64748b;
}

.ew-eval__grade {
  text-align: right;
  font-size: 1.5rem;
  font-weight: 700;
}

.ew-eval__grade small {
  display: block;
  font-size: 0.8rem;
  font-weight: 400;
  color: #64748b;
}

.ew-eval__body {
  line-height: 1.8;
  color: #334155;
  font-size: 0.95rem;
}

.ew-eval__text {
  padding: 12px 16px;
  background: rgba(59,130,246,0.05);
  border-radius: 10px;
  border-left: 3px solid #3b82f6;
}

/* Advice card */
.ew-advice-card {
  background: rgba(245,158,11,0.05);
  border-radius: 12px;
  padding: 16px 20px;
  border: 1px solid rgba(245,158,11,0.2);
  margin-bottom: 20px;
}

.ew-advice-card h4 {
  margin: 0 0 8px;
  font-size: 0.95rem;
  color: #92400e;
}

.ew-advice-card p {
  margin: 0;
  font-size: 0.9rem;
  color: #78350f;
  line-height: 1.6;
}

.ew-subtitle {
  font-size: 1rem;
  font-weight: 600;
  color: #1e293b;
  margin: 20px 0 12px;
}

.ew-note {
  margin-top: 12px;
  font-size: 0.85rem;
  color: #64748b;
  text-align: center;
}

@media print {
  .ew-tabs, .ew-filters {
    display: none !important;
  }
  .ew-panel {
    box-shadow: none;
    border: none;
    background: none;
  }
}
</style>
