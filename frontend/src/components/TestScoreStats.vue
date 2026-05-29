<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  fetchStatsQuery, fetchStudentArchive, fetchClassStats,
  fetchRanking, fetchFailing,
  fetchStatsDepartments, fetchStatsTerms, fetchStatsClasses
} from '../api/testStats'
import { fetchTestItemsPage } from '../api/testItem'

const tabs = [
  { key: 'query', label: '成绩查询' },
  { key: 'archive', label: '学生档案' },
  { key: 'classStats', label: '班级统计' },
  { key: 'ranking', label: '成绩排名' },
  { key: 'failing', label: '不及格查询' }
]
const activeView = ref('query')

// Shared filter dropdowns
const terms = ref([])
const classes = ref([])
const departments = ref([])
const items = ref([])

// ========= Query =========
const records = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)

const filterTerm = ref('')
const filterClass = ref('')
const filterDepartment = ref('')
const filterGradeLabel = ref('')
const filterStuNo = ref('')
const filterItemCode = ref('')
const filterStartDate = ref('')
const filterEndDate = ref('')

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

async function loadQueryResults() {
  loading.value = true
  try {
    const res = await fetchStatsQuery({
      page: page.value,
      pageSize: pageSize.value,
      term: filterTerm.value,
      className: filterClass.value,
      department: filterDepartment.value,
      stuNo: filterStuNo.value,
      itemCode: filterItemCode.value,
      gradeLabel: filterGradeLabel.value,
      startDate: filterStartDate.value,
      endDate: filterEndDate.value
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
  loadQueryResults()
}

function handleReset() {
  filterTerm.value = ''
  filterClass.value = ''
  filterDepartment.value = ''
  filterGradeLabel.value = ''
  filterStuNo.value = ''
  filterItemCode.value = ''
  filterStartDate.value = ''
  filterEndDate.value = ''
  page.value = 1
  loadQueryResults()
}

function goToPage(p) {
  if (p < 1 || p > totalPages.value) return
  page.value = p
  loadQueryResults()
}

function formatStatus(status) {
  return status === 1 ? '正常' : '作废'
}

// ========= Archive =========
const archiveStuNo = ref('')
const archiveRecords = ref([])
const archiveLoading = ref(false)

async function handleLoadArchive() {
  if (!archiveStuNo.value) return
  archiveLoading.value = true
  try {
    const res = await fetchStudentArchive(archiveStuNo.value)
    archiveRecords.value = res.data || []
  } catch (err) {
    console.error(err)
  } finally {
    archiveLoading.value = false
  }
}

// ========= Class Stats =========
const statsTerm = ref('')
const statsClass = ref('')
const statsRecords = ref([])
const statsLoading = ref(false)

async function handleLoadClassStats() {
  if (!statsTerm.value || !statsClass.value) return
  statsLoading.value = true
  try {
    const res = await fetchClassStats({ term: statsTerm.value, className: statsClass.value })
    statsRecords.value = res.data || []
  } catch (err) {
    console.error(err)
  } finally {
    statsLoading.value = false
  }
}

// ========= Ranking =========
const rankTerm = ref('')
const rankClass = ref('')
const rankItem = ref('')
const rankRecords = ref([])
const rankLoading = ref(false)

async function handleLoadRanking() {
  if (!rankTerm.value || !rankClass.value || !rankItem.value) return
  rankLoading.value = true
  try {
    const res = await fetchRanking({ term: rankTerm.value, className: rankClass.value, itemCode: rankItem.value })
    rankRecords.value = res.data || []
  } catch (err) {
    console.error(err)
  } finally {
    rankLoading.value = false
  }
}

// ========= Failing =========
const failTerm = ref('')
const failClass = ref('')
const failRecords = ref([])
const failLoading = ref(false)

async function handleLoadFailing() {
  if (!failTerm.value || !failClass.value) return
  failLoading.value = true
  try {
    const res = await fetchFailing({ term: failTerm.value, className: failClass.value })
    failRecords.value = res.data || []
  } catch (err) {
    console.error(err)
  } finally {
    failLoading.value = false
  }
}

// Load dropdown options
onMounted(() => {
  fetchStatsTerms().then(res => { terms.value = res.data || [] }).catch(() => {})
  fetchStatsClasses().then(res => { classes.value = res.data || [] }).catch(() => {})
  fetchStatsDepartments().then(res => { departments.value = res.data || [] }).catch(() => {})
  fetchTestItemsPage({ pageSize: 200 }).then(res => { items.value = res.data.records || [] }).catch(() => {})
})
</script>

<template>
  <section class="panel">
    <div class="panel__header">
      <div>
        <p class="eyebrow">体测成绩统计</p>
        <h2>成绩查询与统计</h2>
      </div>
    </div>

    <!-- Sub-tabs -->
    <div class="sub-tabs">
      <button
        v-for="tab in tabs"
        :key="tab.key"
        :class="['sub-tabs__btn', activeView === tab.key ? 'sub-tabs__btn--active' : '']"
        @click="activeView = tab.key"
      >{{ tab.label }}</button>
    </div>

    <!-- ============================ -->
    <!-- View: 成绩查询 -->
    <!-- ============================ -->
    <div v-if="activeView === 'query'">
      <div class="filter-bar">
        <select v-model="filterTerm" class="input" style="width:120px">
          <option value="">全部学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="filterClass" class="input" style="width:130px">
          <option value="">全部班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <select v-model="filterDepartment" class="input" style="width:130px">
          <option value="">全部院系</option>
          <option v-for="d in departments" :key="d" :value="d">{{ d }}</option>
        </select>
        <select v-model="filterGradeLabel" class="input" style="width:110px">
          <option value="">全部等级</option>
          <option value="优秀">优秀</option>
          <option value="良好">良好</option>
          <option value="及格">及格</option>
          <option value="不及格">不及格</option>
        </select>
        <input v-model="filterStuNo" class="input" style="width:110px" placeholder="学号" />
        <input v-model="filterItemCode" class="input" style="width:110px" placeholder="项目编码" />
        <input v-model="filterStartDate" class="input" style="width:130px" type="date" placeholder="开始日期" />
        <input v-model="filterEndDate" class="input" style="width:130px" type="date" placeholder="结束日期" />
        <button class="button button--primary button--small" @click="handleSearch">搜索</button>
        <button class="button button--ghost button--small" @click="handleReset">重置</button>
      </div>

      <div v-if="loading" class="empty-state">加载中...</div>
      <div v-else-if="!records.length" class="empty-state">暂无数据，请选择筛选条件后点击搜索</div>
      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>学号</th>
              <th>姓名</th>
              <th>班级</th>
              <th>院系</th>
              <th>学期</th>
              <th>项目编码</th>
              <th>测试值</th>
              <th>得分</th>
              <th>等级</th>
              <th>状态</th>
              <th>录入人</th>
              <th>录入时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in records" :key="r.id">
              <td>{{ r.stuNo }}</td>
              <td><strong>{{ r.stuName }}</strong></td>
              <td>{{ r.className }}</td>
              <td>{{ r.department }}</td>
              <td>{{ r.testTerm }}</td>
              <td>{{ r.itemCode }}</td>
              <td>{{ r.testValue }}</td>
              <td>{{ r.score }}</td>
              <td>
                <span v-if="r.gradeLabel" :class="['grade-badge', `grade-badge--${r.gradeLabel}`]">
                  {{ r.gradeLabel }}
                </span>
              </td>
              <td>
                <span :style="{ color: r.status === 1 ? '#22c55e' : '#ef4444', fontWeight: 600 }">
                  {{ formatStatus(r.status) }}
                </span>
              </td>
              <td>{{ r.operator }}</td>
              <td style="white-space:nowrap">{{ r.createdAt ? new Date(r.createdAt).toLocaleString() : '' }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="pagination">
        <button class="button button--small button--ghost" :disabled="page <= 1" @click="goToPage(page - 1)">上一页</button>
        <span class="pagination__info">第 {{ page }} / {{ totalPages }} 页（共 {{ total }} 条）</span>
        <button class="button button--small button--ghost" :disabled="page >= totalPages" @click="goToPage(page + 1)">下一页</button>
      </div>
    </div>

    <!-- ============================ -->
    <!-- View: 学生档案 -->
    <!-- ============================ -->
    <div v-if="activeView === 'archive'">
      <div class="filter-bar">
        <input v-model="archiveStuNo" class="input" style="width:180px" placeholder="输入学生学号" @keyup.enter="handleLoadArchive" />
        <button class="button button--primary button--small" :disabled="archiveLoading || !archiveStuNo" @click="handleLoadArchive">
          {{ archiveLoading ? '查询中...' : '查询' }}
        </button>
      </div>

      <div v-if="archiveLoading" class="empty-state">加载中...</div>
      <div v-else-if="archiveRecords.length" class="table-wrap">
        <div style="margin-bottom:10px;font-size:0.9rem;color:#475569">
          学号：<strong>{{ archiveStuNo }}</strong>，
          姓名：<strong>{{ archiveRecords[0]?.stuName }}</strong>，
          班级：<strong>{{ archiveRecords[0]?.className }}</strong>，
          院系：<strong>{{ archiveRecords[0]?.department }}</strong>
        </div>
        <table class="table">
          <thead>
            <tr>
              <th>学期</th>
              <th>项目编码</th>
              <th>项目名称</th>
              <th>测试值</th>
              <th>得分</th>
              <th>等级</th>
              <th>状态</th>
              <th>录入人</th>
              <th>备注</th>
              <th>录入时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in archiveRecords" :key="r.id">
              <td><strong>{{ r.testTerm }}</strong></td>
              <td>{{ r.itemCode }}</td>
              <td>{{ r.itemName }}</td>
              <td>{{ r.testValue }}</td>
              <td>{{ r.score }}</td>
              <td>
                <span v-if="r.gradeLabel" :class="['grade-badge', `grade-badge--${r.gradeLabel}`]">
                  {{ r.gradeLabel }}
                </span>
              </td>
              <td>
                <span :style="{ color: r.status === 1 ? '#22c55e' : '#ef4444' }">
                  {{ formatStatus(r.status) }}
                </span>
              </td>
              <td>{{ r.operator }}</td>
              <td>{{ r.remark }}</td>
              <td style="white-space:nowrap">{{ r.createdAt ? new Date(r.createdAt).toLocaleString() : '' }}</td>
            </tr>
          </tbody>
        </table>
        <p style="margin-top:8px;font-size:0.85rem;color:#94a3b8">共 {{ archiveRecords.length }} 条记录</p>
      </div>
      <div v-else class="empty-state">输入学号后点击查询</div>
    </div>

    <!-- ============================ -->
    <!-- View: 班级统计 -->
    <!-- ============================ -->
    <div v-if="activeView === 'classStats'">
      <div class="filter-bar">
        <select v-model="statsTerm" class="input" style="width:140px">
          <option value="">请选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="statsClass" class="input" style="width:140px">
          <option value="">请选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small" :disabled="statsLoading || !statsTerm || !statsClass" @click="handleLoadClassStats">
          {{ statsLoading ? '查询中...' : '查询' }}
        </button>
      </div>

      <div v-if="statsLoading" class="empty-state">加载中...</div>
      <div v-else-if="statsRecords.length" class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>项目编码</th>
              <th>项目名称</th>
              <th>单位</th>
              <th>平均得分</th>
              <th>平均测试值</th>
              <th>总人数</th>
              <th>优秀</th>
              <th>良好</th>
              <th>及格</th>
              <th>不及格</th>
              <th>合格率</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in statsRecords" :key="r.itemCode">
              <td>{{ r.itemCode }}</td>
              <td><strong>{{ r.itemName }}</strong></td>
              <td>{{ r.unit }}</td>
              <td style="font-weight:600">{{ r.avg_score }}</td>
              <td>{{ r.avg_test_value }}</td>
              <td>{{ r.total_count }}</td>
              <td style="color:#166534">{{ r.excellent_count }}</td>
              <td style="color:#1e40af">{{ r.good_count }}</td>
              <td style="color:#92400e">{{ r.pass_count }}</td>
              <td style="color:#991b1b;font-weight:600">{{ r.fail_count }}</td>
              <td>
                {{ r.total_count > 0 ? ((1 - r.fail_count / r.total_count) * 100).toFixed(1) + '%' : '-' }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <div v-else class="empty-state">请选择学期和班级后点击查询</div>
    </div>

    <!-- ============================ -->
    <!-- View: 成绩排名 -->
    <!-- ============================ -->
    <div v-if="activeView === 'ranking'">
      <div class="filter-bar">
        <select v-model="rankTerm" class="input" style="width:140px">
          <option value="">请选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="rankClass" class="input" style="width:140px">
          <option value="">请选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <select v-model="rankItem" class="input" style="width:140px">
          <option value="">请选择项目</option>
          <option v-for="item in items" :key="item.itemCode" :value="item.itemCode">
            {{ item.itemName }} ({{ item.itemCode }})
          </option>
        </select>
        <button class="button button--primary button--small" :disabled="rankLoading || !rankTerm || !rankClass || !rankItem" @click="handleLoadRanking">
          {{ rankLoading ? '查询中...' : '查询' }}
        </button>
      </div>

      <div v-if="rankLoading" class="empty-state">加载中...</div>
      <div v-else-if="rankRecords.length" class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th style="width:50px">排名</th>
              <th>学号</th>
              <th>姓名</th>
              <th>班级</th>
              <th>测试值</th>
              <th>得分</th>
              <th>等级</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(r, idx) in rankRecords" :key="r.stuNo" :class="{ 'rank-even': idx % 2 === 1 }">
              <td>
                <span :class="{ 'rank-top': idx < 3 }" class="rank-num">{{ idx + 1 }}</span>
              </td>
              <td>{{ r.stuNo }}</td>
              <td><strong>{{ r.stuName }}</strong></td>
              <td>{{ r.className }}</td>
              <td>{{ r.testValue }}</td>
              <td style="font-weight:600">{{ r.score }}</td>
              <td>
                <span v-if="r.gradeLabel" :class="['grade-badge', `grade-badge--${r.gradeLabel}`]">
                  {{ r.gradeLabel }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
        <p style="margin-top:8px;font-size:0.85rem;color:#94a3b8">共 {{ rankRecords.length }} 人</p>
      </div>
      <div v-else class="empty-state">请选择学期、班级和项目后点击查询</div>
    </div>

    <!-- ============================ -->
    <!-- View: 不及格查询 -->
    <!-- ============================ -->
    <div v-if="activeView === 'failing'">
      <div class="filter-bar">
        <select v-model="failTerm" class="input" style="width:140px">
          <option value="">请选择学期</option>
          <option v-for="t in terms" :key="t" :value="t">{{ t }}</option>
        </select>
        <select v-model="failClass" class="input" style="width:140px">
          <option value="">请选择班级</option>
          <option v-for="c in classes" :key="c" :value="c">{{ c }}</option>
        </select>
        <button class="button button--primary button--small" :disabled="failLoading || !failTerm || !failClass" @click="handleLoadFailing">
          {{ failLoading ? '查询中...' : '查询' }}
        </button>
      </div>

      <div v-if="failLoading" class="empty-state">加载中...</div>
      <div v-else-if="failRecords.length" class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>学号</th>
              <th>姓名</th>
              <th>班级</th>
              <th>项目编码</th>
              <th>项目名称</th>
              <th>测试值</th>
              <th>得分</th>
              <th>等级</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in failRecords" :key="r.stuNo + '_' + r.itemCode">
              <td>{{ r.stuNo }}</td>
              <td><strong>{{ r.stuName }}</strong></td>
              <td>{{ r.className }}</td>
              <td>{{ r.itemCode }}</td>
              <td>{{ r.itemName }}</td>
              <td>{{ r.testValue }}</td>
              <td style="color:#ef4444;font-weight:600">{{ r.score }}</td>
              <td>
                <span v-if="r.gradeLabel" :class="['grade-badge', `grade-badge--${r.gradeLabel}`]">
                  {{ r.gradeLabel }}
                </span>
              </td>
            </tr>
          </tbody>
        </table>
        <p style="margin-top:8px;font-size:0.85rem;color:#94a3b8">共 {{ failRecords.length }} 条不及格记录</p>
      </div>
      <div v-else class="empty-state">请选择学期和班级后点击查询</div>
    </div>
  </section>
</template>

<style scoped>
.sub-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 16px;
  padding: 4px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  border: 1px solid rgba(22, 50, 79, 0.06);
}
.sub-tabs__btn {
  flex: 1;
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  color: #64748b;
  transition: all 0.2s;
}
.sub-tabs__btn--active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}
.filter-bar {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.grade-badge {
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
}
.grade-badge--优秀 { background: #dcfce7; color: #166534; }
.grade-badge--良好 { background: #dbeafe; color: #1e40af; }
.grade-badge--及格 { background: #fef3c7; color: #92400e; }
.grade-badge--不及格 { background: #fee2e2; color: #991b1b; }
.pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding-top: 16px;
}
.pagination__info {
  font-size: 0.85rem;
  color: #64748b;
}
.rank-num {
  display: inline-block;
  width: 28px;
  height: 28px;
  line-height: 28px;
  text-align: center;
  border-radius: 50%;
  font-size: 0.85rem;
  font-weight: 700;
  background: #f1f5f9;
  color: #64748b;
}
.rank-top {
  background: #fef3c7;
  color: #92400e;
}
</style>
