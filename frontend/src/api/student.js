import http from './http'

export function fetchStudentsPage(params = {}) {
  return http.get('/api/students', { params })
}

export function fetchStudent(stuNo) {
  return http.get(`/api/students/${stuNo}`)
}

export function createStudent(payload) {
  return http.post('/api/students', payload)
}

export function updateStudent(stuNo, payload) {
  return http.put(`/api/students/${stuNo}`, payload)
}

export function deleteStudent(stuNo) {
  return http.delete(`/api/students/${stuNo}`)
}

export function fetchClasses() {
  return http.get('/api/students/classes')
}

export function fetchDepartments() {
  return http.get('/api/students/departments')
}

export function importStudents(formData) {
  return http.post('/api/students/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

export function exportStudents(params = {}) {
  const baseURL = http.defaults.baseURL
  const query = new URLSearchParams()
  if (params.keyword) query.set('keyword', params.keyword)
  if (params.className) query.set('className', params.className)
  if (params.department) query.set('department', params.department)
  window.open(`${baseURL}/api/students/export?${query.toString()}`, '_blank')
}
