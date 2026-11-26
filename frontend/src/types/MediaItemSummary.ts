export type MediaType = 'BOOK' | 'MOVIE'
export interface MediaItemSummary {
  id: number
  title: string
  type: MediaType
}
