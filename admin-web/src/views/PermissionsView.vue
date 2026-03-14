<script setup>
import { onMounted, ref } from 'vue'
import { fetchPermissions } from '../api/system'

const loading = ref(true)
const errorMessage = ref('')
const permissions = ref([])

async function loadPermissions() {
  loading.value = true
  errorMessage.value = ''

  try {
    permissions.value = await fetchPermissions()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '权限列表加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadPermissions)
</script>

<template>
  <section class="surface-card">
    <div class="section-head">
      <div>
        <p class="section-eyebrow">Permissions</p>
        <h3>权限列表</h3>
      </div>
      <button class="ghost-button" type="button" @click="loadPermissions">刷新</button>
    </div>

    <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>
    <p v-else-if="loading" class="muted-text">正在加载权限列表...</p>

    <div v-else class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>权限编码</th>
            <th>权限名称</th>
            <th>模块</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="permission in permissions" :key="permission.id">
            <td>{{ permission.id }}</td>
            <td>{{ permission.permissionCode }}</td>
            <td>{{ permission.permissionName }}</td>
            <td>{{ permission.moduleCode }}</td>
            <td><span class="status-badge">{{ permission.status }}</span></td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
