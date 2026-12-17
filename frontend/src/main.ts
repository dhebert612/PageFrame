import './assets/main.css'

import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { setUnauthorizedHandler } from './api/http'
import { useAuthStore } from './stores/auth'

const app = createApp(App)
app.use(createPinia())
app.use(router)

// If any API call says "not logged in" (session expired, server restarted), go to the login page
setUnauthorizedHandler(() => {
  const auth = useAuthStore()
  if (!auth.isLoggedIn) return
  auth.forget()
  const current = router.currentRoute.value
  router.push({ name: 'login', query: { redirect: current.fullPath } })
})

app.mount('#app')
