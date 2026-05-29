import http from './http'

export function fetchEntryData(term, className) {
  return http.get('/api/test-scores/entry-data', { params: { term, className } })
}

export function batchSaveScores(payload) {
  return http.post('/api/test-scores/batch', payload)
}

export function fetchScoreHistory(params = {}) {
  return http.get('/api/test-scores/history', { params })
}

export function fetchScore(id) {
  return http.get(`/api/test-scores/${id}`)
}

export function updateScore(id, payload) {
  return http.put(`/api/test-scores/${id}`, payload)
}

export function toggleScoreStatus(id, status) {
  return http.put(`/api/test-scores/${id}/status`, { status })
}

export function importScores(formData) {
  return http.post('/api/test-scores/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function exportScores(params = {}) {
  const baseUrl = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/stu_pysical_ssm') + '/api/test-scores/export'
  const qs = new URLSearchParams()
  if (params.term) qs.set('term', params.term)
  if (params.className) qs.set('className', params.className)
  window.open(`${baseUrl}?${qs.toString()}`, '_blank')
}

export function fetchTerms() {
  return http.get('/api/test-scores/terms')
}

export function fetchLogs(params = {}) {
  return http.get('/api/test-scores/logs', { params })
}
