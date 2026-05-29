import http from './http'

export function fetchDistribution(params = {}) {
  return http.get('/api/data-analysis/distribution', { params })
}

export function fetchItemAverages(params = {}) {
  return http.get('/api/data-analysis/item-averages', { params })
}

export function fetchTrend(params = {}) {
  return http.get('/api/data-analysis/trend', { params })
}

export function fetchOverallStats(params = {}) {
  return http.get('/api/data-analysis/overall-stats', { params })
}

export function fetchAnalysisDepartments() {
  return http.get('/api/data-analysis/departments')
}

export function fetchAnalysisTerms() {
  return http.get('/api/data-analysis/terms')
}

export function fetchAnalysisClasses() {
  return http.get('/api/data-analysis/classes')
}

export function fetchAnalysisItems() {
  return http.get('/api/data-analysis/items')
}

export function getReportExcelUrl(term, className) {
  const base = http.defaults.baseURL
  return `${base}/api/data-analysis/report/excel?term=${encodeURIComponent(term)}&className=${encodeURIComponent(className)}`
}
