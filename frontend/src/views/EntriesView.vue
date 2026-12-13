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
    <h1>
        My Entries
    </h1>
    <p v-if="loading">Loading...</p>
    <p v-else-if="error">{{ error }}</p>
    <p v-else-if="entries.length === 0">No Entries</p>
    <ul v-else>
        <li v-for="entry in entries" :key="entry.id">
            {{ entry.mediaItem.title }}
            {{ entry.status }}
        </li>
    </ul>
</template>