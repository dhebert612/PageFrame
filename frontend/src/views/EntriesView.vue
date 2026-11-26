<script setup lang="ts">
    import { ref, onMounted } from 'vue'
    import type { Entry } from '@/types/Entry'
    const url = 'http://localhost:8080/api/v1/entries'
    const entries = ref<Entry[]>([])

    onMounted(async () => {
        const response = await fetch(url)
        const data = await response.json()
        entries.value = data
    })

</script>

<template>
    <h1>
        My Entries
    </h1>
    <ul>
        <li v-for="entry in entries" :key="entry.id">
            {{ entry.mediaItem.title }}
            {{ entry.status }}
        </li>
    </ul>
</template>