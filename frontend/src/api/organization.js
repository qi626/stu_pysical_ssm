import http from './http'

// Tree
export function fetchOrgTree() {
  return http.get('/api/org/tree')
}

// Departments
export function fetchDepartments() {
  return http.get('/api/org/departments')
}
export function createDepartment(data) {
  return http.post('/api/org/departments', data)
}
export function updateDepartment(id, data) {
  return http.put(`/api/org/departments/${id}`, data)
}
export function deleteDepartment(id) {
  return http.delete(`/api/org/departments/${id}`)
}

// Grades
export function fetchGrades() {
  return http.get('/api/org/grades')
}
export function createGrade(data) {
  return http.post('/api/org/grades', data)
}
export function updateGrade(id, data) {
  return http.put(`/api/org/grades/${id}`, data)
}
export function deleteGrade(id) {
  return http.delete(`/api/org/grades/${id}`)
}

// Classes
export function fetchClasses() {
  return http.get('/api/org/classes')
}
export function createClass(data) {
  return http.post('/api/org/classes', data)
}
export function updateClass(id, data) {
  return http.put(`/api/org/classes/${id}`, data)
}
export function updateClassOrder(id, order) {
  return http.put(`/api/org/classes/${id}/order?order=${order}`)
}
export function deleteClass(id) {
  return http.delete(`/api/org/classes/${id}`)
}

// Student assignment
export function fetchClassStudents(className) {
  return http.get(`/api/org/classes/${encodeURIComponent(className)}/students`)
}
export function assignStudents(className, stuNos) {
  return http.post(`/api/org/classes/${encodeURIComponent(className)}/assign`, { stuNos })
}
export function fetchUnassignedStudents(keyword) {
  const params = keyword ? `?keyword=${encodeURIComponent(keyword)}` : ''
  return http.get(`/api/org/students/unassigned${params}`)
}
