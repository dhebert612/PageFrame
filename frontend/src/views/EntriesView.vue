<script setup lang="ts">
    import { ref, onMounted } from 'vue'
    import type { Entry } from '@/types/Entry'
    const url = 'http://localhost:8080/api/v1/entries'
    const entries = ref<Entry[]>([])
    const loading = ref<boolean>(true)
    const error = ref<string|null>(null)

    onMounted(async () => {
        try{
            const response = await fetch(url)
            if(!response.ok) throw new Error(`Request failed with status ${response.status}`)
            const data = await response.json()
            entries.value = data
        }catch(err){
            if (err instanceof Error){
                error.value = err.message
            }else error.value = "Something went wrong"
        }finally{
            loading.value = false
        }

    })

</script>

<template>
    <main class="page">
        <header class="page-header">
            <p class="kicker">PageFrame</p>
            <h1>My Entries</h1>
            <p class="subtitle">Everything on your shelf, read and unread.</p>
        </header>

        <p v-if="loading" class="state">Loading...</p>
        <p v-else-if="error" class="state state--error">{{ error }}</p>
        <p v-else-if="entries.length === 0" class="state">No Entries</p>
        <ul v-else class="shelf">
            <li v-for="entry in entries" :key="entry.id" class="entry-card">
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
    /* hand-drawn-ish highlighter stroke under the title */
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

/* slightly different tilt per card, like photos pinned in a scrapbook */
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

/* strip of washi tape holding the card down */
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