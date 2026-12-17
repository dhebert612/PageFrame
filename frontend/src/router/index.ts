import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

declare module 'vue-router' {
  interface RouteMeta {
    /** Pages anyone can see without logging in */
    guestOnly?: boolean
  }
}

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/entries',
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/AuthView.vue'),
      props: { mode: 'login' },
      meta: { guestOnly: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/AuthView.vue'),
      props: { mode: 'register' },
      meta: { guestOnly: true },
    },
    {
      path: '/entries',
      name: 'entries',
      component: () => import('@/views/EntriesView.vue'),
    },
    {
      path: '/pinboard',
      name: 'pinboard',
      component: () => import('@/views/PinboardView.vue'),
    },
    {
      path: '/books/new',
      name: 'add-book',
      component: () => import('@/views/AddBookView.vue'),
    },
  ],
})

/**
 * Runs before every navigation:
 * - not logged in + private page → /login (remembering where they wanted to go)
 * - logged in + login/register page → their shelf
 */
router.beforeEach(async (to) => {
  const auth = useAuthStore()
  await auth.ensureChecked()

  if (!to.meta.guestOnly && !auth.isLoggedIn) {
    return { name: 'login', query: to.fullPath !== '/entries' ? { redirect: to.fullPath } : {} }
  }
  if (to.meta.guestOnly && auth.isLoggedIn) {
    return { name: 'entries' }
  }
})

export default router
