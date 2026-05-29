import http from './http'

export function fetchOverview(params = {}) {
  return http.get('/api/evaluation/overview', { params })
}

export function fetchFailing(params = {}) {
  return http.get('/api/evaluation/failing', { params })
}

export function fetchWeakItems(params = {}) {
  return http.get('/api/evaluation/weak-items', { params })
}

export function fetchStudentTerms(params = {}) {
  return http.get('/api/evaluation/student-terms', { params })
}

export function fetchPersonalEvaluation(params = {}) {
  return http.get('/api/evaluation/personal-evaluation', { params })
}

export function fetchEvalTerms() {
  return http.get('/api/evaluation/terms')
}

export function fetchEvalClasses() {
  return http.get('/api/evaluation/classes')
}
