import axios from 'axios'

const baseURL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/stu_pysical_ssm'

const http = axios.create({
  baseURL,
  timeout: 10000,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json'
  }
})

http.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result.code !== 200) {
      return Promise.reject(new Error(result.message || '请求失败'))
    }
    return result
  },
  (error) => {
    if (error.response?.status === 401) {
      // Redirect to login — will trigger App.vue to show login page
      window.dispatchEvent(new CustomEvent('auth:unauthorized'))
    }
    const message =
      error.response?.data?.message ||
      error.message ||
      '网络错误'
    return Promise.reject(new Error(message))
  }
)

export default http
