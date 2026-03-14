import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import { initializeAuth, handleAuthExpired } from './store/auth'
import './style.css'

const app = createApp(App)

app.use(router)

handleAuthExpired(() => {
  router.push({ name: 'login' })
})

initializeAuth()
  .catch(() => {})
  .finally(() => {
    app.mount('#app')
  })
