<script setup>
import { ref, onMounted, computed } from 'vue'
import { fetchLogs } from '../api/testScore'

const emit = defineEmits(['close'])

const records = ref([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(15)
const total = ref(0)

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

onMounted(() => {
  loadLogs()
})

async function loadLogs() {
  loading.value = true
  try {
    const res = await fetchLogs({ page: page.value, pageSize: pageSize.value })
    records.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (err) {
    console.error(err)
  } finally {
    loading.value = false
  }
}

function goToPage(p) {
  if (p < 1 || p > totalPages.value) return
  page.value = p
  loadLogs()
}

function formatActionType(type) {
  const map = { INSERT: '录入', UPDATE: '修改', DISABLE: '作废', ENABLE: '恢复', IMPORT: '导入' }
  return map[type] || type
}
</script>

<template>
  <div class="modal-overlay" @click.self="emit('close')">
    <div class="modal modal--wide">
      <div class="modal__header">
        <h2>操作日志</h2>
        <button class="button button--ghost" @click="emit('close')">✕</button>
      </div>

      <div v-if="loading" class="empty-state">加载中...</div>
      <div v-else-if="!records.length" class="empty-state">暂无日志</div>
      <div v-else class="table-wrap">
        <table class="table">
          <thead>
            <tr>
              <th>操作人</th>
              <th>操作类型</th>
              <th>操作对象</th>
              <th>详情</th>
              <th>操作时间</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="r in records" :key="r.id">
              <td>{{ r.operator || '-' }}</td>
              <td>
                <span :class="['log-badge', `log-badge--${r.actionType?.toLowerCase()}`]">
                  {{ formatActionType(r.actionType) }}
                </span>
              </td>
              <td>{{ r.targetType }}<br><small style="color:#94a3b8">{{ r.targetId }}</small></td>
              <td style="max-width:300px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">{{ r.detail }}</td>
              <td style="white-space:nowrap">{{ r.createdAt ? new Date(r.createdAt).toLocaleString() : '' }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- Pagination -->
      <div v-if="total > pageSize" class="pagination">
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
.log-badge {
  padding: 2px 8px;
  border-radius: 6px;
  font-size: 0.8rem;
  font-weight: 600;
}
.log-badge--insert { background: #dcfce7; color: #166534; }
.log-badge--update { background: #dbeafe; color: #1e40af; }
.log-badge--disable { background: #fee2e2; color: #991b1b; }
.log-badge--enable { background: #fef3c7; color: #92400e; }
.log-badge--import { background: #f3e8ff; color: #6b21a8; }
</style>
