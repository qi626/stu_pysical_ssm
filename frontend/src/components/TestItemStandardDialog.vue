<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { fetchStandards, saveStandards } from '../api/testItem'

const props = defineProps({
  itemCode: { type: String, required: true },
  itemName: { type: String, default: '' }
})

const emit = defineEmits(['close'])

const activeGender = ref('男')
const genders = ['男', '女']
const gradeLabels = ['优秀', '良好', '及格', '不及格']

// standardsByGender: { '男': [...], '女': [...] }
const standardsByGender = reactive({})

const loading = ref(false)
const submitting = ref(false)

watch(
  () => props.itemCode,
  async (code) => {
    if (code) await loadData()
  },
  { immediate: true }
)

async function loadData() {
  loading.value = true
  try {
    const res = await fetchStandards(props.itemCode)
    const all = res.data || []
    // Group by gender
    for (const g of genders) {
      const list = all.filter(s => s.gender === g).sort((a, b) => a.sortOrder - b.sortOrder)
      // Ensure 4 rows per gender
      standardsByGender[g] = gradeLabels.map((label, idx) => {
        const existing = list.find(s => s.gradeLabel === label)
        return existing || { gradeLabel: label, score: 0, minValue: null, maxValue: null, sortOrder: idx }
      })
    }
  } catch {
    // Init empty
    for (const g of genders) {
      standardsByGender[g] = gradeLabels.map((label, idx) => ({
        gradeLabel: label, score: 0, minValue: null, maxValue: null, sortOrder: idx
      }))
    }
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  submitting.value = true
  try {
    const allList = []
    for (const g of genders) {
      for (const row of (standardsByGender[g] || [])) {
        allList.push({
          gender: g,
          gradeLabel: row.gradeLabel,
          score: row.score || 0,
          minValue: row.minValue,
          maxValue: row.maxValue,
          sortOrder: row.sortOrder
        })
      }
    }
    await saveStandards(props.itemCode, allList)
    emit('close')
  } catch (err) {
    alert(err.message)
  } finally {
    submitting.value = false
  }
}

function handleClose() {
  emit('close')
}
</script>

<template>
  <div class="modal-overlay" @click.self="handleClose">
    <div class="modal modal--wide">
      <div class="modal__header">
        <h2>评分标准 — {{ itemName }}</h2>
        <button class="button button--ghost" @click="handleClose">✕</button>
      </div>

      <div v-if="loading" class="empty-state">加载中...</div>

      <template v-else>
        <!-- Gender tabs -->
        <div class="tabs">
          <button
            v-for="g in genders"
            :key="g"
            :class="['tabs__btn', activeGender === g ? 'tabs__btn--active' : '']"
            @click="activeGender = g"
          >{{ g }}生</button>
        </div>

        <!-- Standards table -->
        <div class="table-wrap" style="margin-top:12px">
          <table class="table">
            <thead>
              <tr>
                <th style="width:80px">等级</th>
                <th>下限（含）</th>
                <th>上限（不含）</th>
                <th style="width:100px">分值</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in (standardsByGender[activeGender] || [])" :key="row.gradeLabel">
                <td><strong>{{ row.gradeLabel }}</strong></td>
                <td>
                  <input v-model.number="row.minValue" class="input" type="number" step="0.1" placeholder="下限" />
                </td>
                <td>
                  <input v-model.number="row.maxValue" class="input" type="number" step="0.1" placeholder="上限" />
                </td>
                <td>
                  <input v-model.number="row.score" class="input" type="number" step="0.1" placeholder="分值" />
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <p class="hint">提示：下限和上限构成评分区间 [下限, 上限)，当测试值落入此区间时获得对应分值</p>
      </template>

      <div class="modal__footer">
        <button class="button button--ghost" @click="handleClose">取消</button>
        <button class="button button--primary" :disabled="submitting || loading" @click="handleSave">
          {{ submitting ? '保存中...' : '保存标准' }}
        </button>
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
  min-width: 600px;
  max-width: 720px;
}
.modal__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.modal__footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
.tabs {
  display: flex;
  gap: 4px;
  background: #f1f5f9;
  border-radius: 10px;
  padding: 4px;
}
.tabs__btn {
  flex: 1;
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  background: transparent;
  cursor: pointer;
  font-size: 0.9rem;
  color: #64748b;
  transition: all 0.2s;
}
.tabs__btn--active {
  background: #fff;
  color: #1e293b;
  font-weight: 600;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
.hint {
  font-size: 0.8rem;
  color: #94a3b8;
  margin-top: 8px;
}
</style>
