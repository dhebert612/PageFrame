import type { Status } from './Status'
import type { MediaItemSummary } from './MediaItemSummary'

export interface Entry {
  id: number
  status: Status
  rating: number | null
  notes: string | null
  dateAdded: string
  dateStarted: string | null
  dateFinished: string | null
  mediaItem: MediaItemSummary
}
