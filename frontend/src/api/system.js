import http from './http'

// Configs
export function fetchConfigs() {
  return http.get('/api/system/configs')
}
export function updateConfig(key, value) {
  return http.put(`/api/system/configs/${key}`, { value })
}

// Test terms
export function fetchTerms() {
  return http.get('/api/system/terms')
}
export function fetchCurrentTerm() {
  return http.get('/api/system/terms/current')
}
export function createTerm(data) {
  return http.post('/api/system/terms', data)
}
export function updateTerm(id, data) {
  return http.put(`/api/system/terms/${id}`, data)
}
export function deleteTerm(id) {
  return http.delete(`/api/system/terms/${id}`)
}

// Login logs
export function fetchLoginLogs(params) {
  return http.get('/api/system/login-logs', { params })
}

// Operation logs
export function fetchOperationLogs(params) {
  return http.get('/api/system/operation-logs', { params })
}

// Backup / Restore
export function backupDatabase() {
  return http.get('/api/system/backup', { responseType: 'blob' })
}
export function restoreDatabase(sql) {
  return http.post('/api/system/restore', { sql })
}
