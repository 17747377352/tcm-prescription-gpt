<script setup>
import { computed } from 'vue'
import { RouterLink } from 'vue-router'
import { authState, hasPermission } from '../store/auth'

const user = computed(() => authState.user)

const quickLinks = computed(() => [
  {
    name: 'herbs',
    title: '药材管理',
    description: '浏览药材库、剂量范围与禁忌信息',
    permission: 'herb:view',
  },
  {
    name: 'patients',
    title: '患者档案',
    description: '查看患者基础资料与体质信息',
    permission: 'patient:view',
  },
  {
    name: 'consultations',
    title: '问诊记录',
    description: '查看主诉、AI 证型与急症标记',
    permission: 'consultation:view',
  },
  {
    name: 'prescriptions',
    title: '处方记录',
    description: '查看处方总览与审核摘要',
    permission: 'prescription:view',
  },
  {
    name: 'system-users',
    title: '管理员列表',
    description: '查看当前后台账号与登录主体',
    permission: 'system:user:view',
  },
  {
    name: 'system-roles',
    title: '角色模型',
    description: '核对角色定义和授权边界',
    permission: 'system:role:view',
  },
  {
    name: 'system-permissions',
    title: '权限点',
    description: '检查接口权限和模块归属',
    permission: 'system:permission:view',
  },
].filter((item) => hasPermission(item.permission)))
</script>

<template>
  <div class="dashboard-grid">
    <section class="surface-card hero-card">
      <p class="section-eyebrow">Overview</p>
      <h3>当前登录用户：{{ user?.displayName || '--' }}</h3>
      <p class="muted-text">
        你已接入基于 JWT 的管理端登录链路，当前页面展示的是系统级权限总览入口。
      </p>
    </section>

    <section class="stats-grid">
      <article class="stat-card">
        <span class="stat-label">用户名</span>
        <strong>{{ user?.username || '--' }}</strong>
      </article>
      <article class="stat-card">
        <span class="stat-label">角色数</span>
        <strong>{{ user?.roleCodes?.length || 0 }}</strong>
      </article>
      <article class="stat-card">
        <span class="stat-label">权限数</span>
        <strong>{{ user?.permissionCodes?.length || 0 }}</strong>
      </article>
    </section>

    <section class="surface-card full-span">
      <div class="section-head">
        <div>
          <p class="section-eyebrow">Quick Access</p>
          <h3>系统入口</h3>
        </div>
      </div>

      <div class="quick-links">
        <RouterLink
          v-for="item in quickLinks"
          :key="item.name"
          class="quick-link"
          :to="{ name: item.name }"
        >
          <strong>{{ item.title }}</strong>
          <span>{{ item.description }}</span>
        </RouterLink>
      </div>
    </section>

    <section class="surface-card full-span">
      <p class="section-eyebrow">Token</p>
      <h3>调用方式</h3>
      <pre class="code-block">Authorization: Bearer &lt;token&gt;</pre>
    </section>
  </div>
</template>
