import axios from 'axios'
import { clearStoredToken, getStoredToken } from '../utils/authStorage'

export const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const token = getStoredToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status
    if (status === 401) {
      clearStoredToken()
      window.dispatchEvent(new Event('admin-auth-expired'))
    }
    return Promise.reject(error)
  },
)
