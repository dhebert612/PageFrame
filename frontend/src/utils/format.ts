import type { Status } from '@/types/Status'
import type { MediaType } from '@/types/MediaItemSummary'

/** Friendly text for each status, e.g. IN_PROGRESS -> "In progress". */
export const statusLabels: Record<Status, string> = {
  PLANNED: 'Planned',
  IN_PROGRESS: 'In progress',
  FINISHED: 'Finished',
  DROPPED: 'Dropped',
}

export const typeLabels: Record<MediaType, string> = {
  BOOK: 'Book',
  MOVIE: 'Movie',
}

/** Today's date as "YYYY-MM-DD" in the user's own time zone (what LocalDate expects). */
export function todayIso(): string {
  const now = new Date()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  return `${now.getFullYear()}-${month}-${day}`
}

/**
 * "2026-11-25" -> "Nov 25, 2026".
 * Built from the parts on purpose: new Date("2026-11-25") is read as UTC midnight,
 * which shows as the previous day in Montreal.
 */
export function formatDate(iso: string | null | undefined): string {
  if (!iso) return ''
  const parts = iso.split('-').map(Number)
  if (parts.length !== 3 || parts.some(Number.isNaN)) return iso
  const [year, month, day] = parts as [number, number, number]
  return new Date(year, month - 1, day).toLocaleDateString(undefined, {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}

/** ["Frank Herbert", "Brian Herbert"] -> "Frank Herbert & Brian Herbert" */
export function joinNames(names: string[] | undefined): string {
  if (!names || names.length === 0) return ''
  if (names.length === 1) return names[0] ?? ''
  return `${names.slice(0, -1).join(', ')} & ${names[names.length - 1]}`
}
