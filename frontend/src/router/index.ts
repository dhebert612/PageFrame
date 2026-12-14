import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/entries',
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

export default router
