import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import DashboardView from '../views/DashboardView.vue'
import AdminUsersView from '../views/AdminUsersView.vue'
import RolesView from '../views/RolesView.vue'
import PermissionsView from '../views/PermissionsView.vue'
import HerbsView from '../views/HerbsView.vue'
import PatientsView from '../views/PatientsView.vue'
import ConsultationsView from '../views/ConsultationsView.vue'
import PrescriptionsView from '../views/PrescriptionsView.vue'
import AdminLayout from '../layouts/AdminLayout.vue'
import { authState, ensureAuthenticated, hasPermission } from '../store/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { guestOnly: true, title: '管理端登录' },
    },
    {
      path: '/',
      component: AdminLayout,
      meta: { requiresAuth: true, title: '管理台' },
      children: [
        {
          path: '',
          name: 'dashboard',
          component: DashboardView,
          meta: { title: '控制台' },
        },
        {
          path: 'system/users',
          name: 'system-users',
          component: AdminUsersView,
          meta: { permission: 'system:user:view', title: '管理员列表' },
        },
        {
          path: 'system/roles',
          name: 'system-roles',
          component: RolesView,
          meta: { permission: 'system:role:view', title: '角色列表' },
        },
        {
          path: 'system/permissions',
          name: 'system-permissions',
          component: PermissionsView,
          meta: { permission: 'system:permission:view', title: '权限列表' },
        },
        {
          path: 'herbs',
          name: 'herbs',
          component: HerbsView,
          meta: { permission: 'herb:view', title: '药材管理' },
        },
        {
          path: 'patients',
          name: 'patients',
          component: PatientsView,
          meta: { permission: 'patient:view', title: '患者档案' },
        },
        {
          path: 'consultations',
          name: 'consultations',
          component: ConsultationsView,
          meta: { permission: 'consultation:view', title: '问诊记录' },
        },
        {
          path: 'prescriptions',
          name: 'prescriptions',
          component: PrescriptionsView,
          meta: { permission: 'prescription:view', title: '处方记录' },
        },
      ],
    },
  ],
})

router.beforeEach(async (to) => {
  if (to.meta.requiresAuth) {
    const ok = await ensureAuthenticated()
    if (!ok) {
      return {
        name: 'login',
        query: to.name ? { redirect: String(to.fullPath) } : undefined,
      }
    }
    if (to.meta.permission && !hasPermission(to.meta.permission)) {
      return { name: 'dashboard' }
    }
  }

  if (to.meta.guestOnly && authState.token) {
    return { name: 'dashboard' }
  }

  return true
})

export default router
