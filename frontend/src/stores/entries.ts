import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Entry } from '@/types/Entry'
import type { CreateBookRequest } from '@/types/CreateBookRequest'

export const useEntryStore = defineStore('entries', () => {
  const API = 'http://localhost:8080/api/v1'
  const entries = ref<Entry[]>([])
  const loading = ref<boolean>(false)
  const loaded = ref<boolean>(false)
  const error = ref<string|null>(null)
  async function fetchEntries() {
    const url = 'http://localhost:8080/api/v1/entries'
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

  async function addBook(request: CreateBookRequest) {
    const responseAddBook = await fetch(`${API}/media/books`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(request)
    })
    if(!responseAddBook.ok){
      const data = await responseAddBook.json()
      const message = data.message
      throw new Error(message)
    }
    const dataAddBook = await responseAddBook.json()
    const id = dataAddBook.id
    const responseCreateEntry = await fetch(`${API}/entries`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        mediaItemId: id
      })
    })
    if(!responseCreateEntry.ok){
      const data = await responseCreateEntry.json()
      const message = data.message
      throw new Error(message)
    }
    const dataCreateEntry = await responseCreateEntry.json()
    entries.value.push(dataCreateEntry)
  }

  return { entries, loading, loaded, error, fetchEntries, addBook }
})
