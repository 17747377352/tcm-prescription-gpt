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
