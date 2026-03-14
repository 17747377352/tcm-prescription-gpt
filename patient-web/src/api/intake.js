import axios from 'axios'

const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

export async function submitPatientIntake(payload) {
  const { data } = await http.post('/patient-intake/submit', payload)
  return data.data
}

export async function fetchPatientIntakeResult(token) {
  const { data } = await http.get(`/patient-intake/result/${token}`)
  return data.data
}

export async function fetchPublicHerbs(params) {
  const { data } = await http.get('/public/herbs', { params })
  return data.data
}

export async function checkManualFormula(items) {
  const { data } = await http.post('/patient-intake/manual-formula/check', items)
  return data.data
}

export async function submitManualFormula(token, payload) {
  const { data } = await http.post(`/patient-intake/manual-formula/${token}/submit`, payload)
  return data.data
}
