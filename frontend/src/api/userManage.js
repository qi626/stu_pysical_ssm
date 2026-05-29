import http from './http'

export function fetchUsers() {
  return http.get('/api/users')
}
export function fetchUser(id) {
  return http.get(`/api/users/${id}`)
}
export function createUser(data) {
  return http.post('/api/users', data)
}
export function updateUser(id, data) {
  return http.put(`/api/users/${id}`, data)
}
export function setUserStatus(id, status) {
  return http.put(`/api/users/${id}/status`, { status })
}
export function deleteUser(id) {
  return http.delete(`/api/users/${id}`)
}
