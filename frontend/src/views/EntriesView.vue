<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useEntryStore } from '@/stores/entries'
import type { Entry } from '@/types/Entry'
import EntryCard from '@/components/EntryCard.vue'
import FinishDialog from '@/components/FinishDialog.vue'

const store = useEntryStore()

// The entry being finished; the dialog shows while this is set.
const finishing = ref<Entry | null>(null)

onMounted(() => store.fetchEntries())
</script>

<template>
  <main class="page">
    <header class="page-header">
      <div>
        <h1>My Shelf</h1>
        <p class="subtitle">Everything you're reading, watching, and meaning to.</p>
      </div>
      <RouterLink to="/books/new" class="add-link">+ Add a book</RouterLink>
    </header>

    <p v-if="store.loading && !store.loaded" class="state">Loading...</p>
    <p v-else-if="store.error" class="state state--error">{{ store.error }}</p>
    <p v-else-if="store.entries.length === 0 && store.loaded" class="state">
      Your shelf is empty — add your first book.
    </p>
    <ul v-else class="shelf">
      <EntryCard
        v-for="entry in store.entries"
        :key="entry.id"
        :entry="entry"
        @finish="finishing = $event"
      />
    </ul>

    <FinishDialog
      v-if="finishing"
      :entry="finishing"
      @close="finishing = null"
      @done="finishing = null"
    />
  </main>
</template>

<style scoped>
.page {
  max-width: 960px;
  margin: 0 auto;
  padding: 2.5rem 1.5rem 5rem;
}

.page-header {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  justify-content: space-between;
  gap: 1.25rem;
  margin-bottom: 2.75rem;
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

.add-link {
  padding: 0.6rem 1.3rem;
  font-weight: 800;
  letter-spacing: 0.03em;
  text-decoration: none;
  color: #fffaf2;
  background: var(--terracotta);
  border-radius: 999px;
  box-shadow: 0 3px 0 #9c4430;
  transform: rotate(-2deg);
  transition: transform 0.15s ease, background 0.15s ease;
}
.add-link:hover {
  background: #b44f37;
  transform: rotate(0deg) translateY(-1px);
}

.state {
  display: inline-block;
  margin: 1rem 0;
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

.shelf {
  list-style: none;
  margin: 0;
  padding: 0;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 2.25rem 1.75rem;
}
</style>
