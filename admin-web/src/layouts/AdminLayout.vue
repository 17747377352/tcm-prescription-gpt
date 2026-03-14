<script setup>
import { computed } from 'vue'
import { RouterView, useRoute, useRouter } from 'vue-router'
import { authState, logout, hasPermission } from '../store/auth'

const route = useRoute()
const router = useRouter()

const navigationItems = computed(() => {
  const items = [
    { name: 'dashboard', label: '控制台', description: '总览与快捷入口' },
    {
      name: 'herbs',
      label: '药材管理',
      description: '查看药材与禁忌底座',
      permission: 'herb:view',
    },
    {
      name: 'patients',
      label: '患者档案',
      description: '查看患者基础资料',
      permission: 'patient:view',
    },
    {
      name: 'consultations',
      label: '问诊记录',
      description: '查看症状与辨证记录',
      permission: 'consultation:view',
    },
    {
      name: 'prescriptions',
      label: '处方记录',
      description: '查看处方与审核状态',
      permission: 'prescription:view',
    },
    {
      name: 'system-users',
      label: '管理员',
      description: '查看后台账号',
      permission: 'system:user:view',
    },
    {
      name: 'system-roles',
      label: '角色',
      description: '查看角色定义',
      permission: 'system:role:view',
    },
    {
      name: 'system-permissions',
      label: '权限',
      description: '查看权限点',
      permission: 'system:permission:view',
    },
  ]

  return items.filter((item) => !item.permission || hasPermission(item.permission))
})

const pageTitle = computed(() => route.meta.title || '管理台')
const currentUser = computed(() => authState.user)

async function handleLogout() {
  await logout()
  router.replace({ name: 'login' })
}
</script>

<template>
  <div class="admin-shell">
    <aside class="admin-sidebar">
      <div class="brand-card">
        <p class="brand-eyebrow">TCM Admin</p>
        <h1>中药智能抓配平台</h1>
        <p>管理药材知识、权限配置与审核流程。</p>
      </div>

      <nav class="nav-list">
        <RouterLink
          v-for="item in navigationItems"
          :key="item.name"
          class="nav-item"
          :class="{ active: route.name === item.name }"
          :to="{ name: item.name }"
        >
          <span class="nav-label">{{ item.label }}</span>
          <span class="nav-desc">{{ item.description }}</span>
        </RouterLink>
      </nav>

      <div class="security-note">
        <span class="security-chip">JWT</span>
        <p>当前管理端使用 JWT 登录鉴权，登出后进入黑名单失效。</p>
      </div>
    </aside>

    <section class="admin-main">
      <header class="admin-header">
        <div>
          <p class="section-eyebrow">Admin Console</p>
          <h2>{{ pageTitle }}</h2>
        </div>

        <div class="user-panel">
          <div>
            <p class="user-name">{{ currentUser?.displayName || '未登录' }}</p>
            <p class="user-meta">{{ currentUser?.username || '--' }}</p>
          </div>
          <button class="ghost-button" type="button" @click="handleLogout">退出登录</button>
        </div>
      </header>

      <main class="page-content">
        <RouterView />
      </main>
    </section>
  </div>
</template>
