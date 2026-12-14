<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useEntryStore } from '@/stores/entries'
import type { CreateBookRequest } from '@/types/CreateBookRequest'

const store = useEntryStore()
const router = useRouter()

// One ref per input. Text inputs start as '' (empty), number inputs as ''
// too, because an empty number input gives '' rather than a number.
const title = ref('')
const authors = ref('')
const genres = ref('')
const releaseYear = ref<number | ''>('')
const pageCount = ref<number | ''>('')
const isbn = ref('')

const submitting = ref(false)
const formError = ref<string | null>(null)

// "Frank Herbert, Brian Herbert" -> ["Frank Herbert", "Brian Herbert"]
function toList(text: string): string[] {
  return text
    .split(',')
    .map((item) => item.trim())
    .filter((item) => item.length > 0)
}

async function submit() {
  formError.value = null

  const authorList = toList(authors.value)

  // Quick checks so the user gets instant feedback.
  // The backend still validates everything — it is the source of truth.
  if (title.value.trim() === '') {
    formError.value = 'Please add a title.'
    return
  }
  if (authorList.length === 0) {
    formError.value = 'Please add at least one author.'
    return
  }

  // Build the request, leaving out optional fields that are empty.
  const request: CreateBookRequest = {
    title: title.value.trim(),
    authors: authorList,
  }

  const genreList = toList(genres.value)
  if (genreList.length > 0) request.genres = genreList
  if (typeof releaseYear.value === 'number') request.releaseYear = releaseYear.value
  if (typeof pageCount.value === 'number') request.pageCount = pageCount.value
  if (isbn.value.trim() !== '') request.isbn = isbn.value.trim()

  submitting.value = true
  try {
    await store.addBook(request)
    await router.push({ name: 'entries' })
  } catch (err) {
    formError.value = err instanceof Error ? err.message : 'Something went wrong'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="page">
    <RouterLink to="/entries" class="back-link">← Back to my shelf</RouterLink>

    <header class="page-header">
      <p class="kicker">PageFrame</p>
      <h1>Add a book</h1>
      <p class="subtitle">Pin something new to your shelf.</p>
    </header>

    <form class="index-card" @submit.prevent="submit" novalidate>
      <label class="field">
        <span class="label">Title <em>*</em></span>
        <input v-model="title" type="text" placeholder="The Left Hand of Darkness" autocomplete="off" />
      </label>

      <label class="field">
        <span class="label">Authors <em>*</em></span>
        <input v-model="authors" type="text" placeholder="Ursula K. Le Guin" autocomplete="off" />
        <span class="hint">Separate several authors with commas.</span>
      </label>

      <label class="field">
        <span class="label">Genres</span>
        <input v-model="genres" type="text" placeholder="Science Fiction, Classic" autocomplete="off" />
        <span class="hint">Comma-separated, optional.</span>
      </label>

      <div class="field-row">
        <label class="field">
          <span class="label">Year</span>
          <input v-model.number="releaseYear" type="number" placeholder="1969" min="0" />
        </label>

        <label class="field">
          <span class="label">Pages</span>
          <input v-model.number="pageCount" type="number" placeholder="304" min="1" />
        </label>
      </div>

      <label class="field">
        <span class="label">ISBN</span>
        <input v-model="isbn" type="text" placeholder="Optional" autocomplete="off" />
      </label>

      <p v-if="formError" class="form-error" role="alert">{{ formError }}</p>

      <div class="actions">
        <button type="submit" class="btn-primary" :disabled="submitting">
          {{ submitting ? 'Adding…' : 'Add to shelf' }}
        </button>
        <RouterLink to="/entries" class="btn-ghost">Cancel</RouterLink>
      </div>
    </form>
  </main>
</template>

<style scoped>
.page {
  max-width: 640px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 5rem;
}

.back-link {
  display: inline-block;
  margin-bottom: 2rem;
  font-weight: 700;
  font-size: 0.9rem;
  text-decoration: none;
  color: var(--ink-soft);
}
.back-link:hover {
  color: var(--terracotta);
}

/* ---------- header (same look as the entries page) ---------- */
.page-header {
  margin-bottom: 2.5rem;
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
  font-size: clamp(2.2rem, 5vw, 3rem);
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

/* ---------- the form, styled as a lined index card ---------- */
.index-card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 1.4rem;
  padding: 2.4rem 2rem 2rem 3.25rem;
  background-color: var(--card);
  /* faint ruled lines + red margin line, like an index card */
  background-image:
    linear-gradient(90deg, transparent 2.2rem, rgba(196, 89, 63, 0.35) 2.2rem, rgba(196, 89, 63, 0.35) calc(2.2rem + 1.5px), transparent calc(2.2rem + 1.5px)),
    repeating-linear-gradient(transparent 0, transparent 31px, rgba(120, 150, 175, 0.18) 31px, rgba(120, 150, 175, 0.18) 32px);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  transform: rotate(-0.4deg);
}

/* washi tape at the top corners */
.index-card::before,
.index-card::after {
  content: '';
  position: absolute;
  top: -12px;
  width: 90px;
  height: 24px;
  background: var(--tape);
  border-left: 1px dashed rgba(255, 255, 255, 0.6);
  border-right: 1px dashed rgba(255, 255, 255, 0.6);
  box-shadow: 0 1px 2px rgba(59, 47, 42, 0.08);
}
.index-card::before {
  left: 18px;
  transform: rotate(-6deg);
}
.index-card::after {
  right: 18px;
  transform: rotate(5deg);
  background: rgba(127, 145, 96, 0.45);
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
}

.field-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.25rem;
}

.label {
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--ink-soft);
}
.label em {
  font-style: normal;
  color: var(--terracotta);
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

/* hide the number spinners for a cleaner, handwritten look */
input[type='number'] {
  -moz-appearance: textfield;
  appearance: textfield;
}
input[type='number']::-webkit-outer-spin-button,
input[type='number']::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}

.hint {
  font-size: 0.8rem;
  color: var(--ink-soft);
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

/* ---------- buttons ---------- */
.actions {
  display: flex;
  align-items: center;
  gap: 1.25rem;
  margin-top: 0.5rem;
}

.btn-primary {
  padding: 0.7rem 1.6rem;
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
  .field-row {
    grid-template-columns: 1fr;
  }
}
</style>