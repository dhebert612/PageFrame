<script setup lang="ts">
import { computed, ref } from 'vue'

/**
 * Shows a 0–10 rating as five stars with halves (8 -> ★★★★☆).
 * With `readonly` off, each half-star is clickable to pick a rating.
 */
const props = withDefaults(
  defineProps<{
    modelValue?: number | null
    readonly?: boolean
    size?: 'sm' | 'md' | 'lg'
  }>(),
  { modelValue: null, readonly: false, size: 'md' },
)

const emit = defineEmits<{ 'update:modelValue': [value: number | null] }>()

const hoverValue = ref<number | null>(null)
const shown = computed(() => hoverValue.value ?? props.modelValue ?? 0)

function fill(star: number): string {
  if (shown.value >= star * 2) return '100%'
  if (shown.value === star * 2 - 1) return '50%'
  return '0%'
}

const label = computed(() =>
  props.modelValue === null ? 'Not rated' : `${props.modelValue / 2} out of 5 stars`,
)

function pick(value: number) {
  emit('update:modelValue', value)
}
</script>

<template>
  <div
    class="stars"
    :class="[`stars--${size}`, { 'stars--input': !readonly }]"
    :role="readonly ? 'img' : 'group'"
    :aria-label="readonly ? label : `Rating: ${label}`"
    @mouseleave="hoverValue = null"
  >
    <span v-for="star in 5" :key="star" class="star">
      <span class="star-base" aria-hidden="true">★</span>
      <span class="star-fill" :style="{ width: fill(star) }" aria-hidden="true">★</span>

      <template v-if="!readonly">
        <button
          type="button"
          class="half half--left"
          :aria-label="`${star - 0.5} stars`"
          @mouseenter="hoverValue = star * 2 - 1"
          @focus="hoverValue = star * 2 - 1"
          @blur="hoverValue = null"
          @click="pick(star * 2 - 1)"
        />
        <button
          type="button"
          class="half half--right"
          :aria-label="`${star} stars`"
          @mouseenter="hoverValue = star * 2"
          @focus="hoverValue = star * 2"
          @blur="hoverValue = null"
          @click="pick(star * 2)"
        />
      </template>
    </span>
  </div>
</template>

<style scoped>
.stars {
  display: inline-flex;
  gap: 0.1em;
  line-height: 1;
  font-size: 1.25rem;
}
.stars--sm {
  font-size: 1rem;
}
.stars--lg {
  font-size: 2rem;
}

.star {
  position: relative;
  display: inline-block;
}

.star-base {
  color: var(--line);
}

.star-fill {
  position: absolute;
  inset: 0 auto 0 0;
  overflow: hidden;
  white-space: nowrap;
  color: var(--mustard);
  text-shadow: 0 1px 0 rgba(122, 87, 20, 0.25);
  transition: width 0.12s ease;
}

.half {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 50%;
  padding: 0;
  background: transparent;
  border: none;
  cursor: pointer;
}
.half--left {
  left: 0;
}
.half--right {
  right: 0;
}
.half:focus-visible {
  outline: 2px solid var(--terracotta);
  outline-offset: 1px;
  border-radius: 3px;
}

.stars--input .star:hover .star-fill {
  filter: brightness(1.05);
}
</style>
