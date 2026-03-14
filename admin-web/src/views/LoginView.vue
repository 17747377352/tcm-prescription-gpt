<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login } from '../store/auth'

const route = useRoute()
const router = useRouter()

const form = reactive({
  username: 'admin',
  password: 'Admin@123456',
})

const loading = ref(false)
const errorMessage = ref('')

async function handleSubmit() {
  loading.value = true
  errorMessage.value = ''

  try {
    await login(form)
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect)
  } catch (error) {
    errorMessage.value = error?.response?.data?.message || '登录失败，请检查账号或密码'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <section class="login-hero">
      <div class="login-copy">
        <p class="section-eyebrow">Admin Access</p>
        <h1>管理端登录</h1>
        <p class="login-lead">
          进入药材、角色权限和审核管理后台。当前默认账号已预置在初始化 SQL 中。
        </p>
        <div class="login-tags">
          <span>JWT 鉴权</span>
          <span>RBAC 权限</span>
          <span>黑名单登出失效</span>
        </div>
      </div>
    </section>

    <section class="login-card">
      <div class="login-card-head">
        <h2>欢迎回来</h2>
        <p>输入管理员账号继续。</p>
      </div>

      <form class="login-form" @submit.prevent="handleSubmit">
        <label class="field">
          <span>用户名</span>
          <input v-model.trim="form.username" type="text" placeholder="请输入用户名" />
        </label>

        <label class="field">
          <span>密码</span>
          <input v-model="form.password" type="password" placeholder="请输入密码" />
        </label>

        <p v-if="errorMessage" class="form-error">{{ errorMessage }}</p>

        <button class="primary-button" :disabled="loading" type="submit">
          {{ loading ? '登录中...' : '登录管理端' }}
        </button>
      </form>

      <div class="login-tips">
        <p>默认账号：<code>admin</code></p>
        <p>默认密码：<code>Admin@123456</code></p>
      </div>
    </section>
  </div>
</template>
