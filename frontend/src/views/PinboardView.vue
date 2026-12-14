<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useEntryStore } from '@/stores/entries'
import PinCard from '@/components/PinCard.vue'

const store = useEntryStore()

// Finished entries only, most recently finished first.
const pinned = computed(() =>
  store.entries
    .filter((e) => e.status === 'FINISHED')
    .sort((a, b) => (b.dateFinished ?? '').localeCompare(a.dateFinished ?? '')),
)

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

    <section v-else class="corkboard" aria-label="Finished books and movies">
      <p v-if="pinned.length === 0" class="board-empty">
        Nothing pinned yet — finish something on your shelf and it'll land here.
      </p>
      <ul v-else class="board-grid">
        <PinCard v-for="entry in pinned" :key="entry.id" :entry="entry" />
      </ul>
    </section>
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

@media (max-width: 560px) {
  .corkboard {
    padding: 2.5rem 1.25rem;
    border-width: 10px;
  }
}
</style>
