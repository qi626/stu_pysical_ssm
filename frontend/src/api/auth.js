import http from './http'

export function loginAPI(username, password) {
  return http.post('/api/auth/login', { username, password })
}

export function logoutAPI() {
  return http.post('/api/auth/logout')
}

export function fetchMe() {
  return http.get('/api/auth/me')
}

export function changePassword(oldPassword, newPassword) {
  return http.put('/api/auth/password', { oldPassword, newPassword })
}
