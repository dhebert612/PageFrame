<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const props = defineProps<{ mode: 'login' | 'register' }>()

const auth = useAuthStore()
const route = useRoute()
const router = useRouter()

const email = ref('')
const password = ref('')
const displayName = ref('')
const submitting = ref(false)
const formError = ref<string | null>(null)

const isRegister = computed(() => props.mode === 'register')

async function submit() {
  formError.value = null

  // Quick checks for instant feedback; the backend validates everything again.
  if (email.value.trim() === '' || password.value === '') {
    formError.value = 'Please enter your email and password.'
    return
  }
  if (isRegister.value) {
    if (displayName.value.trim() === '') {
      formError.value = 'Please tell us what to call you.'
      return
    }
    if (password.value.length < 8) {
      formError.value = 'Your password needs at least 8 characters.'
      return
    }
  }

  submitting.value = true
  try {
    if (isRegister.value) {
      await auth.register({
        email: email.value.trim(),
        password: password.value,
        displayName: displayName.value.trim(),
      })
    } else {
      await auth.login(email.value.trim(), password.value)
    }
    // Back to where they were headed, or their shelf. Only follow local paths.
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    await router.replace(redirect.startsWith('/') && !redirect.startsWith('//') ? redirect : '/entries')
  } catch (err) {
    formError.value = err instanceof Error ? err.message : 'Something went wrong'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="page">
    <header class="page-header">
      <p class="kicker">PageFrame</p>
      <h1>{{ isRegister ? 'Start your shelf' : 'Welcome back' }}</h1>
      <p class="subtitle">
        {{ isRegister ? 'Keep track of every book and movie you love.' : 'Your shelf missed you.' }}
      </p>
    </header>

    <form class="index-card" novalidate @submit.prevent="submit">
      <label v-if="isRegister" class="field">
        <span class="label">Your name</span>
        <input v-model="displayName" type="text" autocomplete="name" placeholder="Ada" />
      </label>

      <label class="field">
        <span class="label">Email</span>
        <input v-model="email" type="email" autocomplete="email" placeholder="you@example.com" />
      </label>

      <label class="field">
        <span class="label">Password</span>
        <input
          v-model="password"
          type="password"
          :autocomplete="isRegister ? 'new-password' : 'current-password'"
          :placeholder="isRegister ? 'At least 8 characters' : ''"
        />
      </label>

      <p v-if="formError" class="form-error" role="alert">{{ formError }}</p>

      <div class="actions">
        <button type="submit" class="btn-primary" :disabled="submitting">
          <template v-if="submitting">{{ isRegister ? 'Creating…' : 'Logging in…' }}</template>
          <template v-else>{{ isRegister ? 'Create account' : 'Log in' }}</template>
        </button>
        <RouterLink v-if="isRegister" :to="{ name: 'login', query: route.query }" class="btn-ghost">
          I already have an account
        </RouterLink>
        <RouterLink v-else :to="{ name: 'register', query: route.query }" class="btn-ghost">
          Create an account
        </RouterLink>
      </div>
    </form>
  </main>
</template>

<style scoped>
.page {
  max-width: 480px;
  margin: 0 auto;
  padding: 3.5rem 1.5rem 5rem;
}

.page-header {
  margin-bottom: 2.25rem;
  text-align: center;
}

.kicker {
  margin: 0 0 0.35rem;
  font-size: 0.8rem;
  font-weight: 800;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--terracotta);
}

.page-header h1 {
  font-size: clamp(2.1rem, 5vw, 2.8rem);
  display: inline;
  background-image: linear-gradient(
    transparent 62%,
    rgba(207, 155, 53, 0.35) 62%,
    rgba(207, 155, 53, 0.35) 90%,
    transparent 90%
  );
}

.subtitle {
  margin: 0.75rem 0 0;
  font-family: var(--font-display);
  font-style: italic;
  font-size: 1.1rem;
  color: var(--ink-soft);
}

/* ---------- the form, a lined index card like "Add a book" ---------- */
.index-card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 1.4rem;
  padding: 2.4rem 2rem 2rem 3.25rem;
  background-color: var(--card);
  background-image:
    linear-gradient(90deg, transparent 2.2rem, rgba(196, 89, 63, 0.35) 2.2rem, rgba(196, 89, 63, 0.35) calc(2.2rem + 1.5px), transparent calc(2.2rem + 1.5px)),
    repeating-linear-gradient(transparent 0, transparent 31px, rgba(120, 150, 175, 0.18) 31px, rgba(120, 150, 175, 0.18) 32px);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  transform: rotate(0.4deg);
}

.index-card::before {
  content: '';
  position: absolute;
  top: -12px;
  left: 50%;
  width: 96px;
  height: 24px;
  transform: translateX(-50%) rotate(-3deg);
  background: var(--tape);
  border-left: 1px dashed rgba(255, 255, 255, 0.6);
  border-right: 1px dashed rgba(255, 255, 255, 0.6);
  box-shadow: 0 1px 2px rgba(59, 47, 42, 0.08);
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.label {
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--ink-soft);
}

input {
  width: 100%;
  padding: 0.45rem 0.1rem;
  font-family: var(--font-display);
  font-size: 1.15rem;
  color: var(--ink);
  background: transparent;
  border: none;
  border-bottom: 2px dashed var(--line);
  border-radius: 0;
  transition: border-color 0.15s ease;
}
input::placeholder {
  color: #b9a897;
  font-style: italic;
}
input:focus {
  outline: none;
  border-bottom: 2px solid var(--terracotta);
}

.form-error {
  margin: 0;
  padding: 0.75rem 1rem;
  font-family: var(--font-display);
  font-style: italic;
  color: var(--finished-ink);
  background: #fbefec;
  border: 2px dashed var(--rose);
  border-radius: var(--radius);
}

.actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 1rem 1.25rem;
  margin-top: 0.5rem;
}

.btn-primary {
  padding: 0.7rem 1.6rem;
  font: inherit;
  font-weight: 800;
  letter-spacing: 0.03em;
  color: #fffaf2;
  background: var(--terracotta);
  border: none;
  border-radius: 999px;
  box-shadow: 0 3px 0 #9c4430;
  cursor: pointer;
  transition: transform 0.1s ease, box-shadow 0.1s ease, background 0.15s ease;
}
.btn-primary:hover:not(:disabled) {
  background: #b44f37;
}
.btn-primary:active:not(:disabled) {
  transform: translateY(2px);
  box-shadow: 0 1px 0 #9c4430;
}
.btn-primary:disabled {
  opacity: 0.6;
  cursor: progress;
}

.btn-ghost {
  font-weight: 700;
  color: var(--ink-soft);
  text-decoration: none;
}
.btn-ghost:hover {
  color: var(--terracotta);
  text-decoration: underline;
}

@media (max-width: 520px) {
  .index-card {
    padding: 2.2rem 1.25rem 1.5rem 2.75rem;
  }
}
</style>
