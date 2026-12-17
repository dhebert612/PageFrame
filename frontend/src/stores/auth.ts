import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { HttpError, send } from '@/api/http'
import { useEntryStore } from '@/stores/entries'
import type { RegisterRequest, User } from '@/types/User'

/** Who is logged in. The session itself lives in an HttpOnly cookie the browser manages. */
export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  /** Have we asked the backend "who am I?" yet? The router waits for this once, on startup. */
  const checked = ref(false)

  const isLoggedIn = computed(() => user.value !== null)

  async function fetchMe() {
    try {
      user.value = await send<User>('/auth/me')
    } catch (err) {
      if (!(err instanceof HttpError && err.status === 401)) throw err
      user.value = null
    } finally {
      checked.value = true
    }
  }

  async function ensureChecked() {
    if (!checked.value) await fetchMe()
  }

  async function login(email: string, password: string) {
    useEntryStore().reset()
    user.value = await send<User>('/auth/login', 'POST', { email, password })
  }

  async function register(request: RegisterRequest) {
    useEntryStore().reset()
    user.value = await send<User>('/auth/register', 'POST', request)
  }

  async function logout() {
    try {
      await send<void>('/auth/logout', 'POST')
    } finally {
      forget()
    }
  }

  /** Drop everything we know about the user (also used when the session expires). */
  function forget() {
    user.value = null
    useEntryStore().reset()
  }

  return { user, checked, isLoggedIn, fetchMe, ensureChecked, login, register, logout, forget }
})
