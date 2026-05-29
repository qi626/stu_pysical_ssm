<script setup>
import { ref, watch } from 'vue'
import { fetchStudent } from '../api/student'

const props = defineProps({
  stuNo: { type: String, default: '' },
  visible: { type: Boolean, default: false }
})

const emit = defineEmits(['close'])

const loading = ref(false)
const student = ref(null)
const testRecords = ref([])

watch(
  () => props.visible,
  async (show) => {
    if (show && props.stuNo) {
      await loadDetail()
    }
  }
)

async function loadDetail() {
  loading.value = true
  try {
    const res = await fetchStudent(props.stuNo)
    student.value = res.data.student
    testRecords.value = res.data.testRecords || []
  } catch {
    student.value = null
    testRecords.value = []
  } finally {
    loading.value = false
  }
}

function close() { emit('close') }
</script>

<template>
  <div v-if="props.visible" class="modal-overlay" @click.self="close">
    <div class="modal">
      <div class="modal__header">
        <h2 v-if="student">学生档案 - {{ student.stuName }}</h2>
        <h2 v-else>学生档案</h2>
        <button class="button button--ghost" @click="close">✕</button>
      </div>

      <div v-if="loading" class="empty-state">加载中...</div>

      <template v-else-if="student">
        <!-- 基本信息 -->
        <section class="detail-section">
          <h3>基本信息</h3>
          <div class="detail-grid">
            <div class="detail-item"><span class="label">学号</span><span>{{ student.stuNo }}</span></div>
            <div class="detail-item"><span class="label">姓名</span><span>{{ student.stuName }}</span></div>
            <div class="detail-item"><span class="label">性别</span><span>{{ student.gender }}</span></div>
            <div class="detail-item"><span class="label">年龄</span><span>{{ student.age }}</span></div>
            <div class="detail-item"><span class="label">班级</span><span>{{ student.className }}</span></div>
            <div class="detail-item"><span class="label">院系</span><span>{{ student.department }}</span></div>
            <div class="detail-item"><span class="label">联系方式</span><span>{{ student.phone || '-' }}</span></div>
            <div class="detail-item"><span class="label">入学时间</span><span>{{ student.enrollmentDate || '-' }}</span></div>
          </div>
        </section>

        <!-- 体质测试记录 -->
        <section class="detail-section">
          <h3>体质测试记录</h3>
          <div v-if="!testRecords.length" class="empty-state" style="padding:20px">暂无测试记录</div>
          <div v-else class="table-wrap">
            <table class="table">
              <thead>
                <tr>
                  <th>学期</th>
                  <th>身高(cm)</th>
                  <th>体重(kg)</th>
                  <th>BMI</th>
                  <th>总成绩</th>
                  <th>预警</th>
                  <th>更新时间</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="r in testRecords" :key="r.id">
                  <td>{{ r.term }}</td>
                  <td>{{ r.height }}</td>
                  <td>{{ r.weight }}</td>
                  <td>{{ r.bmi }}</td>
                  <td>{{ r.scoreTotal }}</td>
                  <td>{{ r.warningTag || '-' }}</td>
                  <td>{{ r.updatedAt ? new Date(r.updatedAt).toLocaleDateString() : '-' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </template>

      <div v-else class="empty-state">未找到学生信息</div>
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
.modal {
  background: #fff;
  border-radius: 16px;
  padding: 28px;
  min-width: 640px;
  max-width: 800px;
  max-height: 80vh;
  overflow-y: auto;
}
.modal__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.detail-section {
  margin-bottom: 24px;
}
.detail-section h3 {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 12px;
  color: #334155;
  border-left: 3px solid #3b82f6;
  padding-left: 10px;
}
.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}
.detail-item {
  display: flex;
  gap: 8px;
  padding: 8px 12px;
  background: #f8fafc;
  border-radius: 8px;
  font-size: 0.9rem;
}
.detail-item .label {
  color: #64748b;
  min-width: 70px;
}
</style>
