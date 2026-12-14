export type MediaType = 'BOOK' | 'MOVIE'

export interface MediaItemSummary {
  id: number
  title: string
  type: MediaType
  // New fields for the pinboard. Optional so the frontend keeps working
  // before the backend sends them.
  releaseYear?: number | null
  creators?: string[]
}
