export interface User {
  id: number
  email: string
  displayName: string
}

export interface RegisterRequest {
  email: string
  password: string
  displayName: string
}
