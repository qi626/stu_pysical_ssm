<script setup>
import { reactive, ref, nextTick, onMounted, onUnmounted, computed } from 'vue'
import * as echarts from 'echarts'
import html2canvas from 'html2canvas'
import jsPDF from 'jspdf'
import {
  fetchDistribution, fetchItemAverages, fetchTrend, fetchOverallStats,
  fetchAnalysisTerms, fetchAnalysisClasses, fetchAnalysisItems,
  getReportExcelUrl
} from '../api/dataAnalysis'

// ── Sub-tab state ──
const activeTab = ref('distribution')
const tabVisited = reactive({ distribution: true, averages: false, trend: false, report: false })
const chartInstances = {}

function switchTab(tab) {
  activeTab.value = tab
  tabVisited[tab] = true
  nextTick(() => {
    if (chartInstances[tab]) chartInstances[tab].resize()
    else initChart(tab)
  })
}

// ── Filters ──
const terms = ref([])
const classes = ref([])
const items = ref([]) // for reference
const term1 = ref(''); const class1 = ref('') // distribution filters
const term2 = ref(''); const class2 = ref('') // averages filters
const class3 = ref('')                         // trend filter
const term4 = ref(''); const class4 = ref('') // report filters

// ── Data ──
const distributionData = ref([])
const itemAveragesData = ref([])
const trendData = ref([])
const overallStats = ref(null)
const loading = reactive({ dist: false, avg: false, trend: false, report: false })

// ── Computer ──
const gradeColors = { '优秀': '#22c55e', '良好': '#3b82f6', '及格': '#f59e0b', '不及格': '#ef4444' }

// ── Load filter dropdowns ──
onMounted(async () => {
  try {
    const [tRes, cRes, iRes] = await Promise.all([
      fetchAnalysisTerms(), fetchAnalysisClasses(), fetchAnalysisItems()
    ])
    terms.value = tRes.data || []
    classes.value = cRes.data || []
    items.value = iRes.data || []
  } catch { /* ignore */ }
})

// ── Tab 1: Score Distribution ──
async function loadDistribution() {
  if (!term1.value || !class1.value) return
  loading.dist = true
  try {
    const res = await fetchDistribution({ term: term1.value, className: class1.value })
    distributionData.value = res.data || []
    nextTick(() => {
      if (chartInstances['distribution']) renderDistChart()
      else initChart('distribution')
    })
  } catch { /* ignore */ }
  finally { loading.dist = false }
}

function renderDistChart() {
  const inst = chartInstances['distribution']
  if (!inst) return
  const labels = distributionData.value.map(d => d.grade_label || '未知')
  const values = distributionData.value.map(d => Number(d.count || 0))
  const colors = labels.map(l => gradeColors[l] || '#94a3b8')
  const total = values.reduce((a, b) => a + b, 0)

  inst.setOption({
    title: { text: '成绩分布统计', left: 'center', textStyle: { fontSize: 16 } },
    tooltip: { trigger: 'item', formatter: '{b}: {c}人 ({d}%)' },
    color: ['#22c55e', '#3b82f6', '#f59e0b', '#ef4444'],
    series: [
      {
        type: 'pie',
        radius: ['0%', '55%'],
        center: ['25%', '55%'],
        label: { formatter: '{b}\n{d}%' },
        data: distributionData.value.map(d => ({
          name: d.grade_label || '未知',
          value: Number(d.count || 0),
          itemStyle: { color: gradeColors[d.grade_label] || '#94a3b8' }
        }))
      },
      {
        type: 'bar',
        barWidth: 32,
        label: {
          show: true, position: 'top',
          formatter: (p) => `${p.value}人 (${((p.value / total) * 100).toFixed(1)}%)`
        },
        data: distributionData.value.map((d, i) => ({
          value: Number(d.count || 0),
          itemStyle: { color: gradeColors[d.grade_label] || '#94a3b8' }
        })),
        xAxisIndex: 1,
        yAxisIndex: 1
      }
    ],
    xAxis: [
      { show: false },
      {
        gridIndex: 1,
        type: 'category',
        data: labels,
        axisLabel: { fontSize: 12 }
      }
    ],
    yAxis: [
      { show: false },
      {
        gridIndex: 1,
        type: 'value',
        minInterval: 1,
        axisLabel: { fontSize: 11 }
      }
    ],
    grid: [
      { left: '2%', right: '2%', top: '15%', bottom: '5%', width: '46%' },
      { left: '52%', right: '4%', top: '15%', bottom: '5%' }
    ]
  })
}

// ── Tab 2: Per-item Averages ──
async function loadItemAverages() {
  if (!term2.value || !class2.value) return
  loading.avg = true
  try {
    const res = await fetchItemAverages({ term: term2.value, className: class2.value })
    itemAveragesData.value = res.data || []
    nextTick(() => {
      if (chartInstances['averages']) renderAvgChart()
      else initChart('averages')
    })
  } catch { /* ignore */ }
  finally { loading.avg = false }
}

function renderAvgChart() {
  const inst = chartInstances['averages']
  if (!inst) return
  const names = itemAveragesData.value.map(d => d.item_name || '未知')
  const scores = itemAveragesData.value.map(d => Number(d.avg_score || 0))
  const counts = itemAveragesData.value.map(d => Number(d.student_count || 0))

  inst.setOption({
    title: { text: '各项目平均得分', left: 'center', textStyle: { fontSize: 16 } },
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const p = params[0]
        const idx = p.dataIndex
        const d = itemAveragesData.value[idx]
        return `${d.item_name}<br/>平均得分: ${d.avg_score}<br/>平均测试值: ${d.avg_test_value || '-'}<br/>学生人数: ${d.student_count}`
      }
    },
    grid: { left: '3%', right: '4%', top: '15%', bottom: '8%', containLabel: true },
    xAxis: {
      type: 'category',
      data: names,
      axisLabel: { rotate: 30, fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 100,
      axisLabel: { fontSize: 11, formatter: '{value} 分' }
    },
    series: [
      {
        type: 'bar',
        barWidth: '50%',
        label: {
          show: true, position: 'top',
          formatter: (p) => `${p.value}分`
        },
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#3b82f6' },
            { offset: 1, color: '#93c5fd' }
          ]),
          borderRadius: [4, 4, 0, 0]
        },
        data: scores
      }
    ]
  })
}

// ── Tab 3: Historical Trend ──
async function loadTrend() {
  loading.trend = true
  try {
    const params = class3.value ? { className: class3.value } : {}
    const res = await fetchTrend(params)
    trendData.value = res.data || []
    nextTick(() => {
      if (chartInstances['trend']) renderTrendChart()
      else initChart('trend')
    })
  } catch { /* ignore */ }
  finally { loading.trend = false }
}

function renderTrendChart() {
  const inst = chartInstances['trend']
  if (!inst) return
  const terms_list = trendData.value.map(d => d.test_term || '')
  const scores = trendData.value.map(d => Number(d.avg_score || 0))
  const counts = trendData.value.map(d => Number(d.student_count || 0))

  inst.setOption({
    title: {
      text: class3.value ? `${class3.value} 历年体质变化趋势` : '全校历年体质变化趋势',
      left: 'center', textStyle: { fontSize: 16 }
    },
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const p = params[0]
        const idx = p.dataIndex
        const d = trendData.value[idx]
        return `${d.test_term}<br/>平均得分: ${d.avg_score}<br/>参考学生: ${d.student_count}人<br/>总记录数: ${d.total_records}`
      }
    },
    legend: { data: ['平均得分', '参考人数'], top: 30 },
    grid: { left: '3%', right: '4%', top: '22%', bottom: '8%', containLabel: true },
    xAxis: {
      type: 'category',
      data: terms_list,
      axisLabel: { fontSize: 11 }
    },
    yAxis: [
      {
        type: 'value',
        name: '平均得分',
        min: 0,
        max: 100,
        axisLabel: { fontSize: 11, formatter: '{value} 分' }
      },
      {
        type: 'value',
        name: '人数',
        minInterval: 1,
        axisLabel: { fontSize: 11 }
      }
    ],
    series: [
      {
        name: '平均得分',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: { width: 3, color: '#3b82f6' },
        itemStyle: { color: '#3b82f6' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59,130,246,0.3)' },
            { offset: 1, color: 'rgba(59,130,246,0.02)' }
          ])
        },
        data: scores,
        markLine: {
          data: [{ type: 'average', name: '平均值' }],
          label: { formatter: '总平均: {c}分' }
        }
      },
      {
        name: '参考人数',
        type: 'bar',
        yAxisIndex: 1,
        barWidth: '20%',
        itemStyle: { color: 'rgba(245,158,11,0.6)', borderRadius: [2, 2, 0, 0] },
        data: counts
      }
    ]
  })
}

// ── Tab 4: Report Export ──
const reportError = ref('')

async function loadReport() {
  if (!term4.value || !class4.value) return
  loading.report = true
  reportError.value = ''
  try {
    const [statsRes] = await Promise.all([
      fetchOverallStats({ term: term4.value, className: class4.value })
    ])
    overallStats.value = statsRes.data || {}
    if (Object.keys(overallStats.value).length === 0) {
      reportError.value = '该条件下暂无统计数据'
    }
  } catch (err) {
    reportError.value = err.message || '加载统计数据失败'
  } finally {
    loading.report = false
  }
}

const statsList = computed(() => {
  const s = overallStats.value
  if (!s || !Object.keys(s).length) return []
  return [
    { label: '参考学生', value: s.total_students + ' 人', color: '#3b82f6' },
    { label: '总记录数', value: s.total_records + ' 条', color: '#8b5cf6' },
    { label: '平均得分', value: s.avg_score + ' 分', color: '#06b6d4' },
    { label: '优秀人数', value: s.excellent_count + ' 人', color: '#22c55e' },
    { label: '良好人数', value: s.good_count + ' 人', color: '#3b82f6' },
    { label: '及格人数', value: s.pass_count + ' 人', color: '#f59e0b' },
    { label: '不及格人数', value: s.fail_count + ' 人', color: '#ef4444' },
    { label: '合格率', value: s.pass_rate + '%', color: s.pass_rate >= 80 ? '#22c55e' : '#ef4444' }
  ]
})

function exportExcel() {
  window.open(getReportExcelUrl(term4.value, class4.value), '_blank')
}

async function exportPDF() {
  const element = document.getElementById('report-preview')
  if (!element) return
  try {
    const canvas = await html2canvas(element, {
      useCORS: true,
      scale: 2,
      backgroundColor: '#ffffff'
    })
    const imgData = canvas.toDataURL('image/png')
    const pdf = new jsPDF('p', 'mm', 'a4')
    const pdfW = pdf.internal.pageSize.getWidth()
    const pdfH = (canvas.height * pdfW) / canvas.width
    let heightLeft = pdfH
    let position = 0
    const pageH = pdf.internal.pageSize.getHeight() - 20

    pdf.addImage(imgData, 'PNG', 10, 10 + position, pdfW - 20, pdfH)
    heightLeft -= pageH
    while (heightLeft > 0) {
      position = heightLeft - pdfH
      pdf.addPage()
      pdf.addImage(imgData, 'PNG', 10, 10 + position, pdfW - 20, pdfH)
      heightLeft -= pageH
    }
    pdf.save(`体测分析报告_${term4.value}_${class4.value}.pdf`)
  } catch (err) {
    reportError.value = 'PDF导出失败: ' + (err.message || err)
  }
}

function handlePrint() {
  window.print()
}

// ── Chart initialization ──
const chartRefs = {}

function setChartRef(tab, el) {
  if (el) {
    chartRefs[tab] = el
    if (tabVisited[tab]) {
      nextTick(() => {
        if (chartInstances[tab]) chartInstances[tab].resize()
        else initChart(tab)
      })
    }
  }
}

function initChart(tab) {
  const el = chartRefs[tab]
  if (!el) return
  if (chartInstances[tab]) {
    chartInstances[tab].dispose()
  }
  const inst = echarts.init(el)
  chartInstances[tab] = inst
  inst.on('click', () => {})

  switch (tab) {
    case 'distribution': renderDistChart(); break
    case 'averages': renderAvgChart(); break
    case 'trend': renderTrendChart(); break
  }
}

function handleResize() {
  Object.values(chartInstances).forEach(inst => inst?.resize())
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  Object.values(chartInstances).forEach(inst => inst?.dispose())
})
</script>

<template>
  <div class="data-analysis">
    <!-- Sub-tab bar -->
    <div class="da-tabs">
      <button v-for="tab in [
        { key: 'distribution', label: '成绩分布' },
        { key: 'averages', label: '项目平均分' },
        { key: 'trend', label: '历年趋势' },
        { key: 'report', label: '报表导出' }
      ]" :key="tab.key"
        :class="['da-tabs__btn', activeTab === tab.key ? 'da-tabs__btn--active' : '']"
        @click="switchTab(tab.key)">
        {{ tab.label }}
      </button>
    </div>

    <!-- ========== Tab 1: 成绩分布 ========== -->
    <div v-show="activeTab === 'distribution'" class="da-panel">
      <div class="da-filters">
        <select v-model="term1" class="input" style="width:160px">
          <option value="">选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="class1" class="input" style="width:160px">
          <option value="">选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small" :disabled="!term1 || !class1 || loading.dist"
          @click="loadDistribution">
          {{ loading.dist ? '加载中...' : '查询' }}
        </button>
      </div>

      <div v-if="distributionData.length" :ref="(el) => setChartRef('distribution', el)" class="da-chart"></div>
      <p v-else-if="!loading.dist" class="empty-state">请选择学期和班级后点击查询</p>
    </div>

    <!-- ========== Tab 2: 项目平均分 ========== -->
    <div v-show="activeTab === 'averages'" class="da-panel">
      <div class="da-filters">
        <select v-model="term2" class="input" style="width:160px">
          <option value="">选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="class2" class="input" style="width:160px">
          <option value="">选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small" :disabled="!term2 || !class2 || loading.avg"
          @click="loadItemAverages">
          {{ loading.avg ? '加载中...' : '查询' }}
        </button>
      </div>

      <div v-if="itemAveragesData.length" :ref="(el) => setChartRef('averages', el)" class="da-chart"></div>
      <p v-else-if="!loading.avg" class="empty-state">请选择学期和班级后点击查询</p>

      <!-- Data table -->
      <div v-if="itemAveragesData.length" class="table-wrap" style="margin-top:20px">
        <table class="table">
          <thead>
            <tr>
              <th>项目</th><th>平均得分</th><th>平均测试值</th><th>学生人数</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in itemAveragesData" :key="row.item_code">
              <td><strong>{{ row.item_name }}</strong></td>
              <td>{{ row.avg_score }} 分</td>
              <td>{{ row.avg_test_value || '-' }} {{ row.unit || '' }}</td>
              <td>{{ row.student_count }} 人</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- ========== Tab 3: 历年趋势 ========== -->
    <div v-show="activeTab === 'trend'" class="da-panel">
      <div class="da-filters">
        <select v-model="class3" class="input" style="width:200px">
          <option value="">全部班级（全校趋势）</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small" :disabled="loading.trend" @click="loadTrend">
          {{ loading.trend ? '加载中...' : '查询' }}
        </button>
      </div>

      <div v-if="trendData.length" :ref="(el) => setChartRef('trend', el)" class="da-chart"></div>
      <p v-else-if="!loading.trend" class="empty-state">点击查询查看历年体质变化趋势</p>

      <!-- Data table -->
      <div v-if="trendData.length" class="table-wrap" style="margin-top:20px">
        <table class="table">
          <thead>
            <tr>
              <th>学期</th><th>平均得分</th><th>参考学生数</th><th>总记录数</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in trendData" :key="row.test_term">
              <td><strong>{{ row.test_term }}</strong></td>
              <td>{{ row.avg_score }} 分</td>
              <td>{{ row.student_count }} 人</td>
              <td>{{ row.total_records }} 条</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- ========== Tab 4: 报表导出 ========== -->
    <div v-show="activeTab === 'report'" class="da-panel">
      <div class="da-filters">
        <select v-model="term4" class="input" style="width:160px">
          <option value="">选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="class4" class="input" style="width:160px">
          <option value="">选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small" :disabled="!term4 || !class4 || loading.report"
          @click="loadReport">
          {{ loading.report ? '加载中...' : '生成报表' }}
        </button>
      </div>

      <p v-if="reportError" class="message message--error">{{ reportError }}</p>

      <!-- Stats cards -->
      <div v-if="statsList.length" class="da-stats-grid">
        <div v-for="stat in statsList" :key="stat.label" class="da-stat-card"
          :style="{ borderLeftColor: stat.color }">
          <span class="da-stat-label">{{ stat.label }}</span>
          <span class="da-stat-value" :style="{ color: stat.color }">{{ stat.value }}</span>
        </div>
      </div>

      <!-- Report preview area (captured for PDF) -->
      <div v-if="overallStats && Object.keys(overallStats).length" id="report-preview" class="da-report-preview">
        <h2 class="da-report-title">体测成绩分析报告</h2>
        <p class="da-report-meta">学期：{{ term4 }} | 班级：{{ class4 }}</p>

        <table class="table" style="margin-top:16px">
          <thead>
            <tr>
              <th>指标</th><th>数值</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="stat in statsList" :key="stat.label">
              <td>{{ stat.label }}</td>
              <td>{{ stat.value }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Export buttons -->
      <div v-if="overallStats && Object.keys(overallStats).length" class="da-export-actions">
        <button class="button button--primary" @click="exportExcel">
          📊 导出 Excel
        </button>
        <button class="button button--primary" style="background:#dc2626;border-color:#dc2626" @click="exportPDF">
          📄 导出 PDF
        </button>
        <button class="button button--ghost" @click="handlePrint">
          🖨️ 打印
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.data-analysis {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.da-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  padding: 4px;
  background: rgba(255,255,255,0.6);
  border-radius: 12px;
  border: 1px solid rgba(22,50,79,0.06);
}

.da-tabs__btn {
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

.da-tabs__btn--active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.da-panel {
  background: rgba(255,255,255,0.7);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(22,50,79,0.06);
  backdrop-filter: blur(12px);
}

.da-filters {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.da-chart {
  width: 100%;
  height: 420px;
  border-radius: 12px;
  background: #fff;
}

/* Stats cards grid */
.da-stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 12px;
  margin-bottom: 24px;
}

.da-stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 12px;
  background: #fff;
  border-radius: 12px;
  border-left: 4px solid #3b82f6;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
}

.da-stat-label {
  font-size: 0.85rem;
  color: #64748b;
  margin-bottom: 6px;
}

.da-stat-value {
  font-size: 1.3rem;
  font-weight: 700;
}

/* Report preview */
.da-report-preview {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 20px;
  border: 1px solid #e2e8f0;
}

.da-report-title {
  text-align: center;
  font-size: 1.3rem;
  margin: 0 0 6px;
  color: #1e293b;
}

.da-report-meta {
  text-align: center;
  color: #64748b;
  font-size: 0.9rem;
  margin: 0;
}

.da-export-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-top: 20px;
}

@media print {
  .da-tabs,
  .da-filters,
  .da-export-actions {
    display: none !important;
  }
  .da-panel {
    box-shadow: none;
    border: none;
    background: none;
    backdrop-filter: none;
    padding: 0;
  }
  .da-report-preview {
    border: 1px solid #ccc;
  }
  .da-chart {
    break-inside: avoid;
    page-break-after: always;
  }
}
</style>
