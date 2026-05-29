<script setup>
import { reactive, ref } from 'vue'
import { loginAPI } from '../api/auth'

const emit = defineEmits(['login-success'])

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const error = ref('')

async function handleSubmit() {
  if (!form.username || !form.password) {
    error.value = '请输入用户名和密码'
    return
  }
  loading.value = true
  error.value = ''
  try {
    const result = await loginAPI(form.username, form.password)
    emit('login-success', result.data)
  } catch (err) {
    error.value = err.message || '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-wrapper">
    <div class="login-card">
      <p class="eyebrow">Vue 3 + Vite + Axios + Spring MVC REST API</p>
      <h1>学生体质信息管理系统</h1>
      <p class="login-desc">请登录您的账号</p>

      <p v-if="error" class="message message--error">{{ error }}</p>

      <form @submit.prevent="handleSubmit" class="login-form">
        <label class="field">
          <span>用户名</span>
          <input v-model="form.username" class="input" type="text" placeholder="请输入用户名" autofocus />
        </label>
        <label class="field">
          <span>密码</span>
          <input v-model="form.password" class="input" type="password" placeholder="请输入密码" />
        </label>
        <button class="button button--primary button--block" :disabled="loading" type="submit">
          {{ loading ? '登录中...' : '登 录' }}
        </button>
      </form>

      <div class="login-hint">
        <p><strong>测试账号:</strong></p>
        <p>管理员: admin / 123456</p>
        <p>教师: teacher / 123456</p>
        <p>学生: student / 123456</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
.login-card {
  width: 420px;
  max-width: calc(100% - 32px);
  padding: 40px;
  border: 1px solid rgba(22, 50, 79, 0.08);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(16px);
  box-shadow: 0 20px 45px rgba(60, 72, 88, 0.12);
}
.login-card h1 {
  margin: 8px 0 4px;
  font-size: clamp(1.6rem, 3vw, 2rem);
  color: #16324f;
}
.login-desc {
  color: #4b5d70;
  font-size: 0.95rem;
  margin: 0 0 24px;
}
.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.login-form .field span {
  font-size: 0.9rem;
}
.login-hint {
  margin-top: 24px;
  padding: 14px;
  border-radius: 14px;
  background: rgba(15, 118, 110, 0.08);
  color: #166534;
  font-size: 0.85rem;
}
.login-hint p {
  margin: 4px 0;
}
</style>
