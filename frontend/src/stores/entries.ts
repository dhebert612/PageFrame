import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Entry } from '@/types/Entry'

export const useEntryStore = defineStore('entries', () => {
  
  const url = 'http://localhost:8080/api/v1/entries'
  const entries = ref<Entry[]>([])
  const loading = ref<boolean>(false)
  const loaded = ref<boolean>(false)
  const error = ref<string|null>(null)
  async function fetchEntries() {
    loading.value = true
    error.value = null
    try{
      const response = await fetch(url)
      if(!response.ok) throw new Error(`Request failed with status ${response.status}`)
      const data = await response.json()
      entries.value = data
      loaded.value = true
    }catch(err){
      if (err instanceof Error){
        error.value = err.message
      }else error.value = "Something went wrong"
    }finally{
      loading.value = false
    }
  }

  return { entries, loading, loaded, error, fetchEntries }
})
