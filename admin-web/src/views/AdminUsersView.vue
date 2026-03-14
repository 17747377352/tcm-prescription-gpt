<script setup>
import { onMounted, ref } from 'vue'
import { fetchAdminUsers } from '../api/system'

const loading = ref(true)
const errorMessage = ref('')
const users = ref([])

async function loadUsers() {
  loading.value = true
  errorMessage.value = ''

  try {
    users.value = await fetchAdminUsers()
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '管理员列表加载失败'
  } finally {
    loading.value = false
  }
}

onMounted(loadUsers)
</script>

<template>
  <section class="surface-card">
    <div class="section-head">
      <div>
        <p class="section-eyebrow">System Users</p>
        <h3>管理员列表</h3>
      </div>
      <button class="ghost-button" type="button" @click="loadUsers">刷新</button>
    </div>

    <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>
    <p v-else-if="loading" class="muted-text">正在加载管理员列表...</p>

    <div v-else class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>显示名</th>
            <th>角色编码</th>
            <th>状态</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.displayName }}</td>
            <td>{{ user.roleCode || '--' }}</td>
            <td>
              <span class="status-badge">{{ user.status }}</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
