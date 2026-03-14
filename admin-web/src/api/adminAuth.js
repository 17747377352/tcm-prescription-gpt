import { http } from './http'

export async function loginAdmin(payload) {
  const { data } = await http.post('/admin/auth/login', payload)
  return data.data
}

export async function fetchCurrentAdmin() {
  const { data } = await http.get('/admin/auth/me')
  return data.data
}

export async function logoutAdmin() {
  const { data } = await http.post('/admin/auth/logout')
  return data.data
}
