<script setup lang="ts">
import { ref } from 'vue'
import { useEntryStore } from '@/stores/entries'
import type { Entry } from '@/types/Entry'
import StarRating from '@/components/StarRating.vue'
import { joinNames, statusLabels, typeLabels } from '@/utils/format'

const props = defineProps<{ entry: Entry }>()
const emit = defineEmits<{ finish: [entry: Entry] }>()

const store = useEntryStore()
const busy = ref(false)
const confirmingDelete = ref(false)
const actionError = ref<string | null>(null)

async function run(action: () => Promise<unknown>) {
  actionError.value = null
  busy.value = true
  try {
    await action()
  } catch (err) {
    actionError.value = err instanceof Error ? err.message : 'Something went wrong'
  } finally {
    busy.value = false
  }
}

const start = () => run(() => store.startEntry(props.entry.id))
const drop = () => run(() => store.dropEntry(props.entry.id))
const remove = () => run(() => store.deleteEntry(props.entry.id))

</script>

<template>
  <li class="entry-card">
    <span class="media-type">
      {{ typeLabels[entry.mediaItem.type] }}
      <template v-if="entry.mediaItem.releaseYear"> · {{ entry.mediaItem.releaseYear }}</template>
    </span>

    <h2 class="entry-title">{{ entry.mediaItem.title }}</h2>
    <p v-if="entry.mediaItem.creators?.length" class="creators">
      by {{ joinNames(entry.mediaItem.creators) }}
    </p>

    <div class="meta">
      <span class="status" :class="`status--${entry.status}`">{{ statusLabels[entry.status] }}</span>
      <StarRating
        v-if="entry.status === 'FINISHED' && entry.rating !== null"
        :model-value="entry.rating"
        readonly
        size="sm"
      />
    </div>

    <p v-if="entry.notes" class="notes">“{{ entry.notes }}”</p>

    <p v-if="actionError" class="action-error" role="alert">{{ actionError }}</p>

    <!-- actions -->
    <div v-if="!confirmingDelete" class="actions">
      <button
        v-if="entry.status === 'PLANNED' || entry.status === 'DROPPED'"
        type="button"
        class="chip chip--go"
        :disabled="busy"
        @click="start"
      >
        {{ entry.status === 'DROPPED' ? 'Try again' : 'Start' }}
      </button>

      <button
        v-if="entry.status !== 'FINISHED'"
        type="button"
        class="chip chip--done"
        :disabled="busy"
        @click="emit('finish', entry)"
      >
        Finish
      </button>

      <button
        v-if="entry.status === 'FINISHED'"
        type="button"
        class="chip"
        :disabled="busy"
        title="Starts it again — this clears the rating"
        @click="start"
      >
        Revisit
      </button>

      <button
        v-if="entry.status === 'PLANNED' || entry.status === 'IN_PROGRESS'"
        type="button"
        class="chip chip--quiet"
        :disabled="busy"
        @click="drop"
      >
        Drop
      </button>

      <button
        type="button"
        class="chip chip--quiet"
        :disabled="busy"
        aria-label="Remove from shelf"
        @click="confirmingDelete = true"
      >
        Remove
      </button>
    </div>

    <div v-else class="actions confirm">
      <span class="confirm-text">Remove it?</span>
      <button type="button" class="chip chip--danger" :disabled="busy" @click="remove">Yes, remove</button>
      <button type="button" class="chip chip--quiet" :disabled="busy" @click="confirmingDelete = false">
        Keep
      </button>
    </div>
  </li>
</template>

<style scoped>
.entry-card {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 0.55rem;
  min-height: 170px;
  padding: 1.6rem 1.3rem 1.1rem;
  background: var(--card);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  transform: rotate(-1deg);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.entry-card:nth-child(2n) {
  transform: rotate(1.2deg);
}
.entry-card:nth-child(3n) {
  transform: rotate(-0.4deg);
}

.entry-card:hover,
.entry-card:focus-within {
  transform: rotate(0deg) translateY(-4px);
  box-shadow: var(--shadow-lift);
}

/* washi tape */
.entry-card::before {
  content: '';
  position: absolute;
  top: -11px;
  left: 50%;
  width: 84px;
  height: 22px;
  transform: translateX(-50%) rotate(-3deg);
  background: var(--tape);
  border-left: 1px dashed rgba(255, 255, 255, 0.6);
  border-right: 1px dashed rgba(255, 255, 255, 0.6);
  box-shadow: 0 1px 2px rgba(59, 47, 42, 0.08);
}
.entry-card:nth-child(2n)::before {
  transform: translateX(-50%) rotate(4deg);
  background: rgba(201, 123, 123, 0.45);
}
.entry-card:nth-child(3n)::before {
  background: rgba(127, 145, 96, 0.45);
}

.media-type {
  font-size: 0.72rem;
  font-weight: 800;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--ink-soft);
}

.entry-title {
  font-size: 1.35rem;
}

.creators {
  margin: -0.35rem 0 0;
  font-family: var(--font-display);
  font-style: italic;
  font-size: 0.95rem;
  color: var(--ink-soft);
}

.meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.6rem;
  margin-top: 0.15rem;
}

.status {
  padding: 0.2rem 0.75rem;
  font-size: 0.78rem;
  font-weight: 800;
  letter-spacing: 0.06em;
  border-radius: 999px;
  border: 1.5px solid currentColor;
}
.status--PLANNED {
  background: var(--planned-bg);
  color: var(--planned-ink);
}
.status--IN_PROGRESS {
  background: var(--progress-bg);
  color: var(--progress-ink);
}
.status--FINISHED {
  background: var(--finished-bg);
  color: var(--finished-ink);
}
.status--DROPPED {
  background: var(--dropped-bg);
  color: var(--dropped-ink);
}

.notes {
  margin: 0.1rem 0 0;
  font-family: var(--font-display);
  font-style: italic;
  font-size: 0.95rem;
  color: var(--ink-soft);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.action-error {
  margin: 0;
  font-size: 0.85rem;
  font-weight: 700;
  color: var(--finished-ink);
}

/* ---------- action chips ---------- */
.actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.45rem;
  margin-top: auto;
  padding-top: 0.75rem;
  border-top: 1px dashed var(--line);
}

.chip {
  padding: 0.3rem 0.8rem;
  font-size: 0.8rem;
  font-weight: 800;
  color: var(--ink);
  background: var(--paper);
  border: 1.5px solid var(--line);
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.15s ease, border-color 0.15s ease, color 0.15s ease;
}
.chip:hover:not(:disabled) {
  border-color: var(--ink-soft);
}
.chip:disabled {
  opacity: 0.55;
  cursor: progress;
}

.chip--go {
  color: var(--progress-ink);
  background: var(--progress-bg);
  border-color: var(--sage);
}
.chip--done {
  color: var(--finished-ink);
  background: var(--finished-bg);
  border-color: var(--rose);
}
.chip--quiet {
  background: transparent;
  border-color: transparent;
  color: var(--ink-soft);
}
.chip--quiet:hover:not(:disabled) {
  color: var(--finished-ink);
  border-color: transparent;
  text-decoration: underline;
}
.chip--danger {
  color: #fffaf2;
  background: var(--terracotta);
  border-color: var(--terracotta);
}

.confirm-text {
  font-family: var(--font-display);
  font-style: italic;
  color: var(--finished-ink);
  margin-right: 0.15rem;
}
</style>
