<script setup>
import { reactive, ref, computed } from 'vue'
import { createTestItem, updateTestItem } from '../api/testItem'

const props = defineProps({
  item: { type: Object, default: null }
})

const emit = defineEmits(['close', 'saved'])

const form = reactive({
  itemCode: '',
  itemName: '',
  category: '',
  unit: '',
  gender: '通用',
  sortOrder: 0,
  description: ''
})

const submitting = ref(false)
const isEdit = computed(() => !!props.item?.id)

// Pre-fill in edit mode
if (isEdit.value) {
  Object.assign(form, props.item)
}

const title = computed(() => isEdit.value ? '编辑测试项目' : '新增测试项目')

const categoryOptions = ['身体形态', '身体机能', '身体素质']
const genderOptions = ['通用', '男', '女']

async function handleSubmit() {
  if (!form.itemCode || !form.itemName) {
    alert('项目编码和名称不能为空')
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateTestItem(props.item.id, form)
    } else {
      await createTestItem(form)
    }
    emit('saved')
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
    <div class="modal">
      <div class="modal__header">
        <h2>{{ title }}</h2>
        <button class="button button--ghost" @click="handleClose">✕</button>
      </div>

      <div class="form-grid">
        <label class="field">
          <span>项目编码 <em>*</em></span>
          <input v-model="form.itemCode" class="input" :disabled="isEdit" placeholder="如 bmi, vital_capacity" />
        </label>
        <label class="field">
          <span>项目名称 <em>*</em></span>
          <input v-model="form.itemName" class="input" placeholder="如 身高体重/BMI" />
        </label>
        <label class="field">
          <span>分类</span>
          <select v-model="form.category" class="input">
            <option value="">请选择</option>
            <option v-for="c in categoryOptions" :key="c" :value="c">{{ c }}</option>
          </select>
        </label>
        <label class="field">
          <span>单位</span>
          <input v-model="form.unit" class="input" placeholder="如 cm, kg, ml, s" />
        </label>
        <label class="field">
          <span>适用性别</span>
          <select v-model="form.gender" class="input">
            <option v-for="g in genderOptions" :key="g" :value="g">{{ g }}</option>
          </select>
        </label>
        <label class="field">
          <span>排序号</span>
          <input v-model.number="form.sortOrder" class="input" type="number" min="0" />
        </label>
        <label class="field field--full">
          <span>描述</span>
          <input v-model="form.description" class="input" placeholder="备注说明" />
        </label>
      </div>

      <div class="modal__footer">
        <button class="button button--ghost" @click="handleClose">取消</button>
        <button class="button button--primary" :disabled="submitting" @click="handleSubmit">
          {{ submitting ? '保存中...' : '保存' }}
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
.modal {
  background: #fff;
  border-radius: 16px;
  padding: 28px;
  min-width: 520px;
  max-width: 600px;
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
.field--full {
  grid-column: 1 / -1;
}
em {
  color: #ef4444;
  font-style: normal;
}
</style>
