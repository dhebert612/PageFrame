<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useEntryStore } from '@/stores/entries'
import type { Entry } from '@/types/Entry'
import StarRating from '@/components/StarRating.vue'
import { formatDate, todayIso } from '@/utils/format'

const props = defineProps<{ entry: Entry }>()
const emit = defineEmits<{ close: []; done: [] }>()

const store = useEntryStore()
const dialog = ref<HTMLDialogElement | null>(null)

const dateFinished = ref(todayIso())
const rating = ref<number | null>(null)
const notes = ref(props.entry.notes ?? '')
const saving = ref(false)
const formError = ref<string | null>(null)

// <dialog> gives us a real modal: focus is trapped inside, Esc closes it.
onMounted(() => dialog.value?.showModal())

async function save() {
  formError.value = null
  saving.value = true
  try {
    await store.finishEntry(props.entry.id, dateFinished.value, rating.value)

    const newNotes = notes.value.trim()
    if (newNotes !== (props.entry.notes ?? '')) {
      await store.updateNotes(props.entry.id, newNotes === '' ? null : newNotes)
    }

    emit('done')
  } catch (err) {
    formError.value = err instanceof Error ? err.message : 'Something went wrong'
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <dialog ref="dialog" class="finish-dialog" @close="emit('close')">
    <form class="card" @submit.prevent="save">
      <p class="kicker">Finished!</p>
      <h2>{{ entry.mediaItem.title }}</h2>

      <label class="field">
        <span class="label">Finished on</span>
        <input
          v-model="dateFinished"
          type="date"
          required
          :min="entry.dateStarted ?? undefined"
          :max="todayIso()"
        />
        <span v-if="entry.dateStarted" class="hint">
          Started {{ formatDate(entry.dateStarted) }}
        </span>
      </label>

      <div class="field">
        <span class="label">Your rating</span>
        <div class="rating-row">
          <StarRating v-model="rating" size="lg" />
          <button v-if="rating !== null" type="button" class="link-btn" @click="rating = null">
            Clear
          </button>
        </div>
        <span class="hint">{{ rating === null ? 'Optional — leave empty for no rating.' : `${rating / 2} / 5` }}</span>
      </div>

      <label class="field">
        <span class="label">Notes</span>
        <textarea
          v-model="notes"
          rows="4"
          placeholder="What stayed with you?"
        />
      </label>

      <p v-if="formError" class="form-error" role="alert">{{ formError }}</p>

      <div class="actions">
        <button type="submit" class="btn-primary" :disabled="saving">
          {{ saving ? 'Saving…' : 'Pin it to the board' }}
        </button>
        <button type="button" class="link-btn" @click="dialog?.close()">Cancel</button>
      </div>
    </form>
  </dialog>
</template>

<style scoped>
.finish-dialog {
  width: min(480px, calc(100vw - 2rem));
  padding: 0;
  border: none;
  background: transparent;
  overflow: visible;
}

.finish-dialog::backdrop {
  background: rgba(59, 47, 42, 0.4);
  backdrop-filter: blur(2px);
}

.card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  padding: 2.2rem 2rem 1.8rem;
  color: var(--ink);
  background-color: var(--card);
  background-image: repeating-linear-gradient(
    transparent 0,
    transparent 31px,
    rgba(120, 150, 175, 0.16) 31px,
    rgba(120, 150, 175, 0.16) 32px
  );
  border: 1px solid var(--line);
  border-radius: var(--radius);
  box-shadow: var(--shadow-lift);
  transform: rotate(-0.6deg);
}

.card::before {
  content: '';
  position: absolute;
  top: -12px;
  left: 50%;
  width: 96px;
  height: 24px;
  transform: translateX(-50%) rotate(-3deg);
  background: rgba(201, 123, 123, 0.5);
  border-left: 1px dashed rgba(255, 255, 255, 0.6);
  border-right: 1px dashed rgba(255, 255, 255, 0.6);
}

.kicker {
  margin: 0;
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--terracotta);
}

h2 {
  font-size: 1.7rem;
  margin-top: -0.6rem;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
}

.label {
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  color: var(--ink-soft);
}

.hint {
  font-size: 0.8rem;
  color: var(--ink-soft);
}

input,
textarea {
  font-family: var(--font-display);
  font-size: 1.1rem;
  color: var(--ink);
  background: transparent;
  border: none;
  border-bottom: 2px dashed var(--line);
  padding: 0.35rem 0.1rem;
}

textarea {
  resize: vertical;
  font-style: italic;
  line-height: 32px;
  border: 2px dashed var(--line);
  border-radius: 4px;
  padding: 0 0.6rem;
}

input:focus,
textarea:focus {
  outline: none;
  border-color: var(--terracotta);
  border-style: solid;
}

.rating-row {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.form-error {
  margin: 0;
  padding: 0.7rem 1rem;
  font-family: var(--font-display);
  font-style: italic;
  color: var(--finished-ink);
  background: #fbefec;
  border: 2px dashed var(--rose);
  border-radius: var(--radius);
}

.actions {
  display: flex;
  align-items: center;
  gap: 1.25rem;
}

.btn-primary {
  padding: 0.7rem 1.5rem;
  font-weight: 800;
  color: #fffaf2;
  background: var(--terracotta);
  border: none;
  border-radius: 999px;
  box-shadow: 0 3px 0 #9c4430;
  cursor: pointer;
}
.btn-primary:hover:not(:disabled) {
  background: #b44f37;
}
.btn-primary:disabled {
  opacity: 0.6;
  cursor: progress;
}

.link-btn {
  padding: 0;
  font-weight: 700;
  color: var(--ink-soft);
  background: none;
  border: none;
  cursor: pointer;
}
.link-btn:hover {
  color: var(--terracotta);
  text-decoration: underline;
}
</style>
