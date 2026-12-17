<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const leaving = ref(false)

async function logout() {
  leaving.value = true
  try {
    await auth.logout()
  } finally {
    leaving.value = false
    await router.push({ name: 'login' })
  }
}
</script>

<template>
  <nav class="nav" aria-label="Main">
    <RouterLink :to="auth.isLoggedIn ? '/entries' : '/login'" class="brand">PageFrame</RouterLink>

    <div v-if="auth.isLoggedIn" class="right">
      <div class="links">
        <RouterLink to="/entries" class="link">My Shelf</RouterLink>
        <RouterLink to="/pinboard" class="link">Pinboard</RouterLink>
      </div>
      <div class="account">
        <span class="greeting">Hi, {{ auth.user?.displayName }}</span>
        <button type="button" class="logout" :disabled="leaving" @click="logout">Log out</button>
      </div>
    </div>
  </nav>
</template>

<style scoped>
.nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  max-width: 960px;
  margin: 0 auto;
  padding: 1.25rem 1.5rem 0;
}

.brand {
  font-family: var(--font-display);
  font-size: 1.35rem;
  font-weight: 700;
  color: var(--ink);
  text-decoration: none;
}

.links {
  display: flex;
  gap: 0.4rem;
}

.link {
  padding: 0.35rem 0.85rem;
  font-weight: 800;
  font-size: 0.9rem;
  color: var(--ink-soft);
  text-decoration: none;
  border-radius: 999px;
  transition: background 0.15s ease, color 0.15s ease;
}
.link:hover {
  color: var(--ink);
  background: var(--paper-deep);
}

/* RouterLink adds this class to the link for the current page */
.link.router-link-active {
  color: var(--ink);
  background: rgba(207, 155, 53, 0.3);
}

.account {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  margin-left: 0.6rem;
  padding-left: 0.9rem;
  border-left: 1.5px dashed var(--line);
}

.greeting {
  font-family: var(--font-display);
  font-style: italic;
  color: var(--ink-soft);
  white-space: nowrap;
}

.logout {
  padding: 0.35rem 0.85rem;
  font: inherit;
  font-weight: 800;
  font-size: 0.85rem;
  color: var(--ink-soft);
  background: transparent;
  border: 1.5px solid var(--line);
  border-radius: 999px;
  cursor: pointer;
  transition: color 0.15s ease, border-color 0.15s ease;
}
.logout:hover:not(:disabled) {
  color: var(--terracotta);
  border-color: var(--terracotta);
}

.right {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 0.4rem;
}

@media (max-width: 560px) {
  .greeting {
    display: none;
  }
}
</style>
