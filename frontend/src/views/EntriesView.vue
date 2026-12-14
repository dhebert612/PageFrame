<script setup lang="ts">
import { onMounted } from 'vue'
import { useEntryStore } from '@/stores/entries'

const store = useEntryStore()

onMounted(() => store.fetchEntries())
</script>

<template>
    <main class="page">
        <header class="page-header">
            <div>
                <p class="kicker">PageFrame</p>
                <h1>My Entries</h1>
                <p class="subtitle">Everything on your shelf, read and unread.</p>
            </div>
            <RouterLink to="/books/new" class="add-link">+ Add a book</RouterLink>
        </header>

        <p v-if="store.loading" class="state">Loading...</p>
        <p v-else-if="store.error" class="state state--error">{{ store.error }}</p>
        <p v-else-if="store.entries.length === 0 && store.loaded" class="state">No Entries</p>
        <ul v-else class="shelf">
            <li v-for="entry in store.entries" :key="entry.id" class="entry-card">
                <span class="media-type">{{ entry.mediaItem.type }}</span>
                <h2 class="entry-title">{{ entry.mediaItem.title }}</h2>
                <span class="status" :class="`status--${entry.status}`">
                    {{ entry.status }}
                </span>
            </li>
        </ul>
    </main>
</template>

<style scoped>
.page {
    max-width: 960px;
    margin: 0 auto;
    padding: 3.5rem 1.5rem 5rem;
}

/* ---------- header ---------- */
.page-header {
    display: flex;
    flex-wrap: wrap;
    align-items: flex-end;
    justify-content: space-between;
    gap: 1.25rem;
    margin-bottom: 2.75rem;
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

/* "+ Add a book" as a little sticker button */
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

/* ---------- loading / error / empty ---------- */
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

/* ---------- the shelf (grid of cards) ---------- */
.shelf {
    list-style: none;
    margin: 0;
    padding: 0;
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
    gap: 2.25rem 1.75rem;
}

.entry-card {
    position: relative;
    display: flex;
    flex-direction: column;
    gap: 0.6rem;
    min-height: 150px;
    padding: 1.6rem 1.3rem 1.2rem;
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

.entry-card:hover {
    transform: rotate(0deg) translateY(-4px);
    box-shadow: var(--shadow-lift);
}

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
    color: var(--ink-soft);
}

.entry-title {
    font-size: 1.35rem;
    flex: 1;
}

/* ---------- status sticker ---------- */
.status {
    align-self: flex-start;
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
</style>