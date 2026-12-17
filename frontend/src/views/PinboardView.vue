<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useEntryStore } from '@/stores/entries'
import PinCard from '@/components/PinCard.vue'
import type { Entry } from '@/types/Entry'
import type { MediaType } from '@/types/MediaItemSummary'

type TypeFilter = 'ALL' | MediaType
type SortKey = 'recent' | 'rating' | 'title'

const store = useEntryStore()

const typeFilter = ref<TypeFilter>('ALL')
const sortKey = ref<SortKey>('recent')
const query = ref('')

const typeOptions: { value: TypeFilter; label: string }[] = [
  { value: 'ALL', label: 'All' },
  { value: 'BOOK', label: 'Books' },
  { value: 'MOVIE', label: 'Movies' },
]

const sortOptions: { value: SortKey; label: string }[] = [
  { value: 'recent', label: 'Recently finished' },
  { value: 'rating', label: 'Highest rated' },
  { value: 'title', label: 'Title A–Z' },
]

const byRecent = (a: Entry, b: Entry) => (b.dateFinished ?? '').localeCompare(a.dateFinished ?? '')

const comparators: Record<SortKey, (a: Entry, b: Entry) => number> = {
  recent: byRecent,
  // Unrated entries go last; ties fall back to most recent
  rating: (a, b) => (b.rating ?? -1) - (a.rating ?? -1) || byRecent(a, b),
  title: (a, b) => a.mediaItem.title.localeCompare(b.mediaItem.title, undefined, { sensitivity: 'base' }),
}

/** Everything finished, before any filter: the board's total. */
const finished = computed(() => store.entries.filter((e) => e.status === 'FINISHED'))

const pinned = computed(() => {
  const q = query.value.trim().toLowerCase()
  return finished.value
    .filter((e) => typeFilter.value === 'ALL' || e.mediaItem.type === typeFilter.value)
    .filter(
      (e) =>
        q === '' ||
        e.mediaItem.title.toLowerCase().includes(q) ||
        (e.mediaItem.creators ?? []).some((name) => name.toLowerCase().includes(q)),
    )
    .sort(comparators[sortKey.value])
})

const isFiltered = computed(() => typeFilter.value !== 'ALL' || query.value.trim() !== '')

function resetFilters() {
  typeFilter.value = 'ALL'
  query.value = ''
}

onMounted(() => {
  if (!store.loaded) store.fetchEntries()
})
</script>

<template>
  <main class="page">
    <header class="page-header">
      <h1>Pinboard</h1>
      <p class="subtitle">Everything you've finished. Tap a card to see what you thought.</p>
    </header>

    <p v-if="store.loading && !store.loaded" class="state">Loading...</p>
    <p v-else-if="store.error" class="state state--error">{{ store.error }}</p>

    <template v-else>
      <div v-if="finished.length > 0" class="toolbar" role="search">
        <div class="segmented" role="group" aria-label="Show">
          <button
            v-for="option in typeOptions"
            :key="option.value"
            type="button"
            class="segment"
            :aria-pressed="typeFilter === option.value"
            @click="typeFilter = option.value"
          >
            {{ option.label }}
          </button>
        </div>

        <label class="search">
          <span class="visually-hidden">Search the board</span>
          <input v-model="query" type="search" placeholder="Search titles or authors…" autocomplete="off" />
        </label>

        <label class="sort">
          <span class="sort-label">Sort by</span>
          <select v-model="sortKey">
            <option v-for="option in sortOptions" :key="option.value" :value="option.value">
              {{ option.label }}
            </option>
          </select>
        </label>
      </div>

      <p v-if="finished.length > 0" class="count" aria-live="polite">
        <template v-if="isFiltered">Showing {{ pinned.length }} of {{ finished.length }}</template>
        <template v-else>{{ finished.length }} pinned</template>
      </p>

      <section class="corkboard" aria-label="Finished books and movies">
        <p v-if="finished.length === 0" class="board-empty">
          Nothing pinned yet — finish something on your shelf and it'll land here.
        </p>
        <div v-else-if="pinned.length === 0" class="board-empty">
          <p>Nothing on the board matches that.</p>
          <button type="button" class="reset" @click="resetFilters">Show everything</button>
        </div>
        <ul v-else class="board-grid">
          <PinCard v-for="entry in pinned" :key="entry.id" :entry="entry" />
        </ul>
      </section>
    </template>
  </main>
</template>

<style scoped>
.page {
  max-width: 1040px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 5rem;
}

.page-header {
  margin-bottom: 2.25rem;
}

.page-header h1 {
  font-size: clamp(2.2rem, 5vw, 3.2rem);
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

.state {
  display: inline-block;
  padding: 0.9rem 1.4rem;
  font-family: var(--font-display);
  font-style: italic;
  font-size: 1.15rem;
  color: var(--ink-soft);
  background: var(--card);
  border: 2px dashed var(--line);
  border-radius: var(--radius);
}
.state--error {
  color: var(--finished-ink);
  border-color: var(--rose);
  background: #fbefec;
}

/* ---------- the corkboard ---------- */
.corkboard {
  position: relative;
  min-height: 420px;
  padding: 3rem 2.25rem 3.25rem;
  border-radius: 10px;
  /* cork: warm base + speckles */
  background-color: #c79a68;
  background-image:
    radial-gradient(rgba(90, 55, 25, 0.35) 1px, transparent 1.5px),
    radial-gradient(rgba(255, 235, 200, 0.25) 1px, transparent 1.5px),
    radial-gradient(rgba(110, 70, 35, 0.25) 2px, transparent 2.5px);
  background-size: 13px 13px, 19px 19px, 31px 31px;
  background-position: 0 0, 7px 9px, 15px 4px;
  /* wooden frame */
  border: 14px solid #8a5a35;
  box-shadow:
    inset 0 0 0 2px rgba(0, 0, 0, 0.12),
    inset 0 6px 18px rgba(60, 35, 15, 0.35),
    0 10px 30px rgba(59, 47, 42, 0.25);
}

.board-grid {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(210px, 1fr));
  gap: 2.75rem 2rem;
}

.board-empty {
  margin: 4rem auto;
  max-width: 340px;
  padding: 1.2rem 1.4rem;
  font-family: var(--font-display);
  font-style: italic;
  font-size: 1.1rem;
  text-align: center;
  color: var(--ink-soft);
  background: var(--card);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  transform: rotate(-1.5deg);
}

/* ---------- filter & sort toolbar ---------- */
.toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.75rem 1rem;
  margin-bottom: 0.9rem;
}

.segmented {
  display: inline-flex;
  padding: 3px;
  background: var(--paper-deep);
  border: 1.5px solid var(--line);
  border-radius: 999px;
}

.segment {
  padding: 0.35rem 1rem;
  font: inherit;
  font-size: 0.85rem;
  font-weight: 800;
  color: var(--ink-soft);
  background: transparent;
  border: 0;
  border-radius: 999px;
  cursor: pointer;
  transition: background 0.15s ease, color 0.15s ease;
}
.segment:hover {
  color: var(--ink);
}
.segment[aria-pressed='true'] {
  color: var(--ink);
  background: var(--card);
  box-shadow: 0 1px 3px rgba(59, 47, 42, 0.18);
}

.search {
  flex: 1 1 220px;
}
.search input {
  width: 100%;
  padding: 0.5rem 0.95rem;
  font: inherit;
  font-size: 0.95rem;
  color: var(--ink);
  background: var(--card);
  border: 1.5px solid var(--line);
  border-radius: 999px;
}

.sort {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  margin-left: auto;
}
.sort-label {
  font-size: 0.78rem;
  font-weight: 800;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--ink-soft);
}
.sort select {
  padding: 0.45rem 0.8rem;
  font: inherit;
  font-size: 0.9rem;
  font-weight: 700;
  color: var(--ink);
  background: var(--card);
  border: 1.5px solid var(--line);
  border-radius: var(--radius);
  cursor: pointer;
}

.search input:focus-visible,
.sort select:focus-visible,
.segment:focus-visible,
.reset:focus-visible {
  outline: 2px solid var(--mustard);
  outline-offset: 2px;
}

.count {
  margin: 0 0 1.1rem;
  font-family: var(--font-display);
  font-style: italic;
  color: var(--ink-soft);
}

.board-empty p {
  margin: 0 0 0.6rem;
}
.reset {
  font: inherit;
  font-weight: 800;
  font-style: normal;
  font-size: 0.85rem;
  color: var(--finished-ink);
  background: none;
  border: 0;
  text-decoration: underline;
  cursor: pointer;
}

.visually-hidden {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip: rect(0 0 0 0);
  white-space: nowrap;
}

@media (max-width: 560px) {
  .sort {
    margin-left: 0;
  }
}

@media (max-width: 560px) {
  .corkboard {
    padding: 2.5rem 1.25rem;
    border-width: 10px;
  }
}
</style>
