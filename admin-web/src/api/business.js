import { http } from './http'

export async function fetchHerbs(params) {
  const { data } = await http.get('/herbs', { params })
  return data.data
}

export async function createHerb(payload) {
  const { data } = await http.post('/herbs', payload)
  return data.data
}

export async function updateHerb(id, payload) {
  const { data } = await http.put(`/herbs/${id}`, payload)
  return data.data
}

export async function fetchPatients(params) {
  const { data } = await http.get('/patients', { params })
  return data.data
}

export async function createPatient(payload) {
  const { data } = await http.post('/patients/admin', payload)
  return data.data
}

export async function updatePatient(id, payload) {
  const { data } = await http.put(`/patients/${id}`, payload)
  return data.data
}

export async function fetchConsultations(params) {
  const { data } = await http.get('/consultations', { params })
  return data.data
}

export async function fetchConsultationDetail(id) {
  const { data } = await http.get(`/consultations/${id}`)
  return data.data
}

export async function createConsultation(payload) {
  const { data } = await http.post('/consultations/admin', payload)
  return data.data
}

export async function updateConsultation(id, payload) {
  const { data } = await http.put(`/consultations/${id}`, payload)
  return data.data
}

export async function fetchPrescriptions(params) {
  const { data } = await http.get('/prescriptions', { params })
  return data.data
}

export async function generatePrescriptionDraftFromConsultation(consultationId) {
  const { data } = await http.post(`/prescriptions/generate-from-consultation/${consultationId}`)
  return data.data
}

export async function updatePrescriptionDraft(id, payload) {
  const { data } = await http.put(`/prescriptions/${id}/draft`, payload)
  return data.data
}

export async function fetchPrescriptionDetail(id) {
  const { data } = await http.get(`/prescriptions/${id}`)
  return data.data
}

export async function reviewPrescription(id, payload) {
  const { data } = await http.post(`/prescriptions/${id}/reviews`, payload)
  return data.data
}
