export interface CreateBookRequest {
    title: string
    authors: string[]
    releaseYear?: number
    genres?: string[]
    pageCount?: number
    isbn?: string
    workId?: string
}