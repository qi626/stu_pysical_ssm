import http from './http'

export function fetchStatsQuery(params = {}) {
  return http.get('/api/test-stats/query', { params })
}

export function fetchStudentArchive(stuNo) {
  return http.get(`/api/test-stats/archive/${stuNo}`)
}

export function fetchClassStats(params = {}) {
  return http.get('/api/test-stats/class-stats', { params })
}

export function fetchRanking(params = {}) {
  return http.get('/api/test-stats/ranking', { params })
}

export function fetchFailing(params = {}) {
  return http.get('/api/test-stats/failing', { params })
}

export function fetchStatsDepartments() {
  return http.get('/api/test-stats/departments')
}

export function fetchStatsTerms() {
  return http.get('/api/test-stats/terms')
}

export function fetchStatsClasses() {
  return http.get('/api/test-stats/classes')
}
