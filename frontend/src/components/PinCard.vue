<script setup lang="ts">
import { ref } from 'vue'
import type { Entry } from '@/types/Entry'
import StarRating from '@/components/StarRating.vue'
import { formatDate, joinNames, typeLabels } from '@/utils/format'

defineProps<{ entry: Entry }>()

const flipped = ref(false)
</script>

<template>
  <li class="pin">
    <button
      type="button"
      class="flip-card"
      :class="{ 'is-flipped': flipped }"
      :aria-pressed="flipped"
      :aria-label="`${entry.mediaItem.title} — ${flipped ? 'showing your review' : 'showing details'}. Press to flip.`"
      @click="flipped = !flipped"
    >
      <span class="flip-inner">
        <!-- FRONT: details about the book / movie -->
        <span class="face face--front" :aria-hidden="flipped">
          <span class="cover" :class="`cover--${entry.mediaItem.type}`">
            <span class="cover-initial">{{ entry.mediaItem.title.charAt(0) }}</span>
            <span class="cover-type">{{ typeLabels[entry.mediaItem.type] }}</span>
          </span>

          <span class="front-body">
            <span class="title">{{ entry.mediaItem.title }}</span>
            <span v-if="entry.mediaItem.creators?.length" class="creators">
              by {{ joinNames(entry.mediaItem.creators) }}
            </span>
            <span v-if="entry.mediaItem.releaseYear" class="year">{{ entry.mediaItem.releaseYear }}</span>
            <span class="finished-on">Finished {{ formatDate(entry.dateFinished) }}</span>
          </span>

          <span class="flip-hint" aria-hidden="true">tap to flip ↻</span>
        </span>

        <!-- BACK: your rating and notes -->
        <span class="face face--back" :aria-hidden="!flipped">
          <span class="back-label">Your take</span>

          <span class="rating">
            <StarRating :model-value="entry.rating" readonly size="lg" />
            <span class="rating-text">
              {{ entry.rating === null ? 'No rating' : `${entry.rating / 2} / 5` }}
            </span>
          </span>

          <span class="notes" :class="{ 'notes--empty': !entry.notes }">
            {{ entry.notes ?? 'No notes yet.' }}
          </span>

          <span class="dates">
            <template v-if="entry.dateStarted">{{ formatDate(entry.dateStarted) }} → </template>
            {{ formatDate(entry.dateFinished) }}
          </span>
        </span>
      </span>
    </button>
  </li>
</template>

<style scoped>
.pin {
  position: relative;
  perspective: 1200px;
  transform: rotate(-1.5deg);
}
.pin:nth-child(2n) {
  transform: rotate(1.8deg);
}
.pin:nth-child(3n) {
  transform: rotate(-0.5deg);
}
.pin:nth-child(5n) {
  transform: rotate(2.4deg);
}

/* the push pin */
.pin::before {
  content: '';
  position: absolute;
  z-index: 3;
  top: -9px;
  left: 50%;
  width: 18px;
  height: 18px;
  transform: translateX(-50%);
  border-radius: 50%;
  background: radial-gradient(circle at 35% 30%, #f3a08a, var(--terracotta) 55%, #8f3a27);
  box-shadow: 0 3px 4px rgba(40, 25, 15, 0.45);
}
.pin:nth-child(2n)::before {
  background: radial-gradient(circle at 35% 30%, #c9d6a8, var(--sage) 55%, #4f5e36);
}
.pin:nth-child(3n)::before {
  background: radial-gradient(circle at 35% 30%, #f3d38a, var(--mustard) 55%, #8a6418);
}

.flip-card {
  display: block;
  width: 100%;
  padding: 0;
  font: inherit;
  text-align: left;
  color: inherit;
  background: none;
  border: none;
  cursor: pointer;
  border-radius: var(--radius);
}
.flip-card:focus-visible {
  outline: 3px solid var(--mustard);
  outline-offset: 6px;
}

/* Both faces sit in the same grid cell, so the card is as tall as its taller side. */
.flip-inner {
  display: grid;
  transform-style: preserve-3d;
  transition: transform 0.6s cubic-bezier(0.4, 0.2, 0.2, 1);
}
.is-flipped .flip-inner {
  transform: rotateY(180deg);
}
.flip-card:hover:not(.is-flipped) .flip-inner {
  transform: rotateY(-8deg);
}

.face {
  grid-area: 1 / 1;
  display: flex;
  flex-direction: column;
  min-height: 300px;
  background: var(--card);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  box-shadow: 0 2px 3px rgba(40, 25, 15, 0.18), 0 10px 22px rgba(40, 25, 15, 0.22);
  backface-visibility: hidden;
  -webkit-backface-visibility: hidden;
  overflow: hidden;
}

/* ---------- front ---------- */
.cover {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 120px;
  color: rgba(255, 250, 242, 0.92);
}
.cover--BOOK {
  background:
    repeating-linear-gradient(90deg, rgba(255, 255, 255, 0.05) 0 2px, transparent 2px 9px),
    linear-gradient(135deg, var(--terracotta), #9c4430);
}
.cover--MOVIE {
  background:
    repeating-linear-gradient(90deg, rgba(255, 255, 255, 0.05) 0 2px, transparent 2px 9px),
    linear-gradient(135deg, var(--sage), #55653c);
}

.cover-initial {
  font-family: var(--font-display);
  font-size: 4rem;
  font-weight: 700;
  line-height: 1;
  text-shadow: 0 2px 0 rgba(0, 0, 0, 0.12);
}

.cover-type {
  position: absolute;
  top: 0.7rem;
  left: 0.8rem;
  font-size: 0.68rem;
  font-weight: 800;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.front-body {
  display: flex;
  flex-direction: column;
  gap: 0.3rem;
  padding: 1rem 1.2rem 0.4rem;
}

.title {
  font-family: var(--font-display);
  font-size: 1.35rem;
  font-weight: 600;
  line-height: 1.2;
}

.creators {
  font-family: var(--font-display);
  font-style: italic;
  color: var(--ink-soft);
}

.year {
  font-size: 0.85rem;
  font-weight: 700;
  color: var(--ink-soft);
}

.finished-on {
  margin-top: 0.4rem;
  font-size: 0.8rem;
  font-weight: 800;
  letter-spacing: 0.04em;
  color: var(--finished-ink);
}

.flip-hint {
  margin-top: auto;
  padding: 0.6rem 1.2rem 0.8rem;
  font-family: var(--font-display);
  font-style: italic;
  font-size: 0.85rem;
  color: #b9a897;
  text-align: right;
}

/* ---------- back ---------- */
.face--back {
  transform: rotateY(180deg);
  gap: 0.9rem;
  padding: 1.4rem 1.3rem 1.1rem;
  background-color: var(--card);
  background-image: repeating-linear-gradient(
    transparent 0,
    transparent 27px,
    rgba(120, 150, 175, 0.16) 27px,
    rgba(120, 150, 175, 0.16) 28px
  );
}

.back-label {
  font-size: 0.72rem;
  font-weight: 800;
  letter-spacing: 0.18em;
  text-transform: uppercase;
  color: var(--terracotta);
}

.rating {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.rating-text {
  font-size: 0.85rem;
  font-weight: 800;
  color: var(--ink-soft);
}

.notes {
  flex: 1;
  font-family: var(--font-display);
  font-style: italic;
  font-size: 1.05rem;
  line-height: 28px;
  color: var(--ink);
  overflow-wrap: anywhere;
}
.notes--empty {
  color: #b9a897;
}

.dates {
  font-size: 0.8rem;
  font-weight: 700;
  color: var(--ink-soft);
  border-top: 1px dashed var(--line);
  padding-top: 0.6rem;
}

@media (prefers-reduced-motion: reduce) {
  .flip-inner {
    transition: none;
  }
  .flip-card:hover:not(.is-flipped) .flip-inner {
    transform: none;
  }
}
</style>
