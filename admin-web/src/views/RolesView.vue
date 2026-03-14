<script setup>
import { onMounted, ref } from 'vue'
import { fetchRoles } from '../api/system'

const loading = ref(true)
const errorMessage = ref('')
const roles = ref([])

async function loadRoles() {
  loading.value = true
  errorMessage.value = ''

  try {
    roles.value = await fetchRoles()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '角色列表加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadRoles)
</script>

<template>
  <section class="surface-card">
    <div class="section-head">
      <div>
        <p class="section-eyebrow">Roles</p>
        <h3>角色列表</h3>
      </div>
      <button class="ghost-button" type="button" @click="loadRoles">刷新</button>
    </div>

    <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>
    <p v-else-if="loading" class="muted-text">正在加载角色列表...</p>

    <div v-else class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>角色编码</th>
            <th>角色名称</th>
            <th>状态</th>
            <th>备注</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="role in roles" :key="role.id">
            <td>{{ role.id }}</td>
            <td>{{ role.roleCode }}</td>
            <td>{{ role.roleName }}</td>
            <td><span class="status-badge">{{ role.status }}</span></td>
            <td>{{ role.remark || '--' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
