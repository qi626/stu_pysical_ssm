<script setup>
import { computed, reactive, watch } from 'vue'

const props = defineProps({
  modelValue: { type: Object, required: true },
  submitting: { type: Boolean, default: false },
  mode: { type: String, default: 'create' }
})

const emit = defineEmits(['update:modelValue', 'submit', 'cancel'])

const localForm = reactive(createDefaultForm())

watch(
  () => props.modelValue,
  (value) => {
    Object.assign(localForm, createDefaultForm(), value || {})
  },
  { immediate: true, deep: true }
)

watch(
  localForm,
  () => {
    emit('update:modelValue', { ...localForm })
  },
  { deep: true }
)

const title = computed(() => (props.mode === 'edit' ? '修改学生信息' : '添加学生信息'))
const submitText = computed(() => {
  if (props.submitting) {
    return props.mode === 'edit' ? '更新中...' : '添加中...'
  }
  return props.mode === 'edit' ? '更新信息' : '添加学生'
})

function handleSubmit() { emit('submit') }

function createDefaultForm() {
  return {
    stuNo: '', stuName: '', gender: '', age: 18, className: '',
    department: '', phone: '', enrollmentDate: ''
  }
}
</script>

<template>
  <section class="panel form-panel">
    <div class="panel__header">
      <div>
        <p class="eyebrow">{{ props.mode === 'edit' ? '编辑' : '新增' }}</p>
        <h2>{{ title }}</h2>
      </div>
      <button
        v-if="props.mode === 'edit'"
        class="button button--ghost"
        :disabled="props.submitting"
        @click="emit('cancel')"
      >取消编辑</button>
    </div>
    <div class="form-grid">
      <label class="field">
        <span>学号</span>
        <input v-model="localForm.stuNo" class="input" :disabled="props.mode === 'edit'" type="text" />
      </label>
      <label class="field">
        <span>姓名</span>
        <input v-model="localForm.stuName" class="input" type="text" />
      </label>
      <label class="field">
        <span>性别</span>
        <select v-model="localForm.gender" class="input">
          <option value="男">男</option>
          <option value="女">女</option>
        </select>
      </label>
      <label class="field">
        <span>年龄</span>
        <input v-model.number="localForm.age" class="input" type="number" min="1" />
      </label>
      <label class="field">
        <span>班级</span>
        <input v-model="localForm.className" class="input" type="text" />
      </label>
      <label class="field">
        <span>院系</span>
        <input v-model="localForm.department" class="input" type="text" />
      </label>
      <label class="field">
        <span>联系方式</span>
        <input v-model="localForm.phone" class="input" type="text" placeholder="手机号" />
      </label>
      <label class="field">
        <span>入学时间</span>
        <input v-model="localForm.enrollmentDate" class="input" type="date" />
      </label>
    </div>
    <button class="button button--primary button--block" :disabled="props.submitting" @click="handleSubmit">
      {{ submitText }}
    </button>
  </section>
</template>
