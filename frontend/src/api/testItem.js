import http from './http'

export function fetchTestItemsPage(params = {}) {
  return http.get('/api/test-items', { params })
}

export function fetchTestItem(id) {
  return http.get(`/api/test-items/${id}`)
}

export function createTestItem(payload) {
  return http.post('/api/test-items', payload)
}

export function updateTestItem(id, payload) {
  return http.put(`/api/test-items/${id}`, payload)
}

export function deleteTestItem(id) {
  return http.delete(`/api/test-items/${id}`)
}

export function toggleTestItemStatus(id, status) {
  return http.put(`/api/test-items/${id}/status`, { status })
}

export function fetchCategories() {
  return http.get('/api/test-items/categories')
}

// Scoring standards
export function fetchStandards(itemCode) {
  return http.get(`/api/test-items/${itemCode}/standards`)
}

export function saveStandards(itemCode, list) {
  return http.post(`/api/test-items/${itemCode}/standards`, list)
}
