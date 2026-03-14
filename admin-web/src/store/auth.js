import { reactive } from 'vue'
import { fetchCurrentAdmin, loginAdmin, logoutAdmin } from '../api/adminAuth'
import { clearStoredToken, getStoredToken, setStoredToken } from '../utils/authStorage'

export const authState = reactive({
  token: getStoredToken(),
  user: null,
  initialized: false,
})

let authExpiredHandler = null

export function handleAuthExpired(callback) {
  authExpiredHandler = callback
  window.addEventListener('admin-auth-expired', async () => {
    clearAuthState()
    if (authExpiredHandler) {
      await authExpiredHandler()
    }
  })
}

export async function initializeAuth() {
  if (authState.initialized) {
    return
  }
  if (!authState.token) {
    authState.initialized = true
    return
  }
  try {
    authState.user = await fetchCurrentAdmin()
  } catch (error) {
    clearAuthState()
  } finally {
    authState.initialized = true
  }
}

export async function ensureAuthenticated() {
  if (!authState.initialized) {
    await initializeAuth()
  }
  return Boolean(authState.token && authState.user)
}

export async function login(payload) {
  const result = await loginAdmin(payload)
  authState.token = result.accessToken
  authState.user = result.userInfo
  authState.initialized = true
  setStoredToken(result.accessToken)
  return result
}

export async function logout() {
  try {
    await logoutAdmin()
  } catch (error) {
    // Ignore server logout failures and clear local state.
  } finally {
    clearAuthState()
  }
}

export function hasPermission(permissionCode) {
  return authState.user?.permissionCodes?.includes(permissionCode) ?? false
}

function clearAuthState() {
  authState.token = ''
  authState.user = null
  authState.initialized = true
  clearStoredToken()
}
