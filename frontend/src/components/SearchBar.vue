<script setup>
import { ref, onMounted } from 'vue'
import { fetchClasses, fetchDepartments } from '../api/student'

const props = defineProps({
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['search', 'reset'])

const keyword = ref('')
const className = ref('')
const department = ref('')
const classOptions = ref([])
const departmentOptions = ref([])

onMounted(async () => {
  try {
    const [cr, dr] = await Promise.all([fetchClasses(), fetchDepartments()])
    classOptions.value = cr.data || []
    departmentOptions.value = dr.data || []
  } catch { /* ignore */ }
})

function onSearch() {
  emit('search', {
    keyword: keyword.value.trim(),
    className: className.value,
    department: department.value
  })
}

function onReset() {
  keyword.value = ''
  className.value = ''
  department.value = ''
  emit('reset')
}
</script>

<template>
  <section class="panel toolbar">
    <div class="toolbar__content">
      <div>
        <p class="eyebrow">查询</p>
        <h2>学生信息</h2>
      </div>
      <div class="toolbar__form">
        <input
          v-model="keyword"
          class="input"
          type="text"
          placeholder="学号或姓名"
          @keyup.enter="onSearch"
        />
        <select v-model="className" class="input" style="max-width:130px">
          <option value="">全部班级</option>
          <option v-for="c in classOptions" :key="c" :value="c">{{ c }}</option>
        </select>
        <select v-model="department" class="input" style="max-width:150px">
          <option value="">全部院系</option>
          <option v-for="d in departmentOptions" :key="d" :value="d">{{ d }}</option>
        </select>
        <button class="button button--primary" :disabled="props.loading" @click="onSearch">
          {{ props.loading ? '搜索中...' : '搜索' }}
        </button>
        <button class="button button--ghost" :disabled="props.loading" @click="onReset">
          重置
        </button>
      </div>
    </div>
  </section>
</template>
