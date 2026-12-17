/**
 * The one place that talks to the backend.
 *
 * - Cookies: fetch sends our session cookie automatically (same origin via nginx / the Vite proxy).
 * - CSRF: Spring keeps a token in the XSRF-TOKEN cookie. Every POST/PATCH/DELETE must echo it in the
 *   X-XSRF-TOKEN header. If we don't have the cookie yet, we ask /auth/csrf to set it first.
 * - 401: the session is gone (logged out, expired, server restarted) → tell the app so it can go to /login.
 */

export const API = '/api/v1'

const SAFE_METHODS = ['GET', 'HEAD', 'OPTIONS']

let onUnauthorized: () => void = () => {}

/** main.ts registers what to do when the backend says "not logged in". */
export function setUnauthorizedHandler(handler: () => void) {
  onUnauthorized = handler
}

function readCookie(name: string): string | null {
  const match = document.cookie.split('; ').find((part) => part.startsWith(`${name}=`))
  return match ? decodeURIComponent(match.slice(name.length + 1)) : null
}

async function csrfToken(forceRefresh = false): Promise<string | null> {
  if (forceRefresh || !readCookie('XSRF-TOKEN')) {
    await fetch(`${API}/auth/csrf`)
  }
  return readCookie('XSRF-TOKEN')
}

async function request(path: string, method: string, body: unknown, freshCsrf = false): Promise<Response> {
  const headers: Record<string, string> = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (!SAFE_METHODS.includes(method)) {
    const token = await csrfToken(freshCsrf)
    if (token) headers['X-XSRF-TOKEN'] = token
  }
  return fetch(`${API}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })
}

export class HttpError extends Error {
  constructor(
    message: string,
    readonly status: number,
  ) {
    super(message)
  }
}

/**
 * Sends a request and returns the parsed JSON.
 * On an error status it throws an HttpError carrying the backend's ErrorResponse message.
 */
export async function send<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  let response = await request(path, method, body)

  // A stale CSRF token (e.g. right after logging out) → get a new one and try once more
  if (response.status === 403 && !SAFE_METHODS.includes(method)) {
    response = await request(path, method, body, true)
  }

  if (response.status === 401 && !path.startsWith('/auth/')) {
    onUnauthorized()
  }

  if (!response.ok) {
    let message = `Request failed with status ${response.status}`
    try {
      const data = await response.json()
      if (data && typeof data.message === 'string') message = data.message
    } catch {
      // body wasn't JSON — keep the generic message
    }
    throw new HttpError(message, response.status)
  }

  // 201/200 with JSON, or 204 No Content (e.g. delete, logout) with nothing to parse
  if (response.status === 204) return undefined as T
  return (await response.json()) as T
}
