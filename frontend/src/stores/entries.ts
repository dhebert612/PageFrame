import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Entry } from '@/types/Entry'
import type { CreateBookRequest } from '@/types/CreateBookRequest'
import { todayIso } from '@/utils/format'

const API = '/api/v1'

/**
 * Sends a request to the backend and returns the parsed JSON.
 * On an error status it throws an Error carrying the backend's ErrorResponse message.
 */
async function send<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const response = await fetch(`${API}${path}`, {
    method,
    headers: body !== undefined ? { 'Content-Type': 'application/json' } : undefined,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  if (!response.ok) {
    let message = `Request failed with status ${response.status}`
    try {
      const data = await response.json()
      if (data && typeof data.message === 'string') message = data.message
    } catch {
      // body wasn't JSON — keep the generic message
    }
    throw new Error(message)
  }

  // 204 No Content (e.g. delete) has no body to parse
  if (response.status === 204) return undefined as T
  return (await response.json()) as T
}

export const useEntryStore = defineStore('entries', () => {
  const entries = ref<Entry[]>([])
  const loading = ref<boolean>(false)
  const loaded = ref<boolean>(false)
  const error = ref<string | null>(null)

  /** Swap an updated entry into the list so every page sees the change. */
  function replaceEntry(updated: Entry) {
    const index = entries.value.findIndex((e) => e.id === updated.id)
    if (index === -1) entries.value.push(updated)
    else entries.value[index] = updated
  }

  async function fetchEntries() {
    loading.value = true
    error.value = null
    try {
      entries.value = await send<Entry[]>('/entries')
      loaded.value = true
    } catch (err) {
      error.value = err instanceof Error ? err.message : 'Something went wrong'
    } finally {
      loading.value = false
    }
  }

  // The actions below let errors escape, so the component that called them
  // can show the message where the user is looking.

  async function addBook(request: CreateBookRequest) {
    const book = await send<{ id: number }>('/media/books', 'POST', request)
    const entry = await send<Entry>('/entries', 'POST', { mediaItemId: book.id })
    entries.value.push(entry)
  }

  async function startEntry(id: number) {
    const updated = await send<Entry>(`/entries/${id}/start`, 'POST', {
      dateStarted: todayIso(),
    })
    replaceEntry(updated)
    return updated
  }

  async function finishEntry(id: number, dateFinished: string, rating: number | null) {
    const updated = await send<Entry>(`/entries/${id}/finish`, 'POST', { dateFinished, rating })
    replaceEntry(updated)
    return updated
  }

  async function dropEntry(id: number) {
    const updated = await send<Entry>(`/entries/${id}/drop`, 'POST')
    replaceEntry(updated)
    return updated
  }

  async function updateNotes(id: number, notes: string | null) {
    const updated = await send<Entry>(`/entries/${id}/notes`, 'PATCH', { notes })
    replaceEntry(updated)
    return updated
  }

  async function deleteEntry(id: number) {
    await send<void>(`/entries/${id}`, 'DELETE')
    entries.value = entries.value.filter((e) => e.id !== id)
  }

  return {
    entries,
    loading,
    loaded,
    error,
    fetchEntries,
    addBook,
    startEntry,
    finishEntry,
    dropEntry,
    updateNotes,
    deleteEntry,
  }
})
