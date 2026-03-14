import { http } from './http'

export async function fetchAdminUsers() {
  const { data } = await http.get('/system/admin-users')
  return data.data
}

export async function fetchRoles() {
  const { data } = await http.get('/system/roles')
  return data.data
}

export async function fetchPermissions() {
  const { data } = await http.get('/system/permissions')
  return data.data
}
