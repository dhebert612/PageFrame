import { test as base, expect, type Page } from '@playwright/test'

export { expect }

export interface TestUser {
  email: string
  password: string
  displayName: string
}

export function newUser(): TestUser {
  const id = `${Date.now()}-${Math.floor(Math.random() * 100000)}`
  return { email: `e2e-${id}@example.com`, password: 'e2e-password-123', displayName: `Tester ${id}` }
}

/**
 * Creates an account through the API (fast, no UI) and leaves the page's browser context logged in.
 * page.request shares cookies with the page, so the session and CSRF cookies land in the browser too.
 */
export async function registerViaApi(page: Page, user: TestUser = newUser()): Promise<TestUser> {
  await page.request.get('/api/v1/auth/csrf')
  const csrf = (await page.context().cookies()).find((c) => c.name === 'XSRF-TOKEN')?.value
  const response = await page.request.post('/api/v1/auth/register', {
    data: user,
    headers: csrf ? { 'X-XSRF-TOKEN': csrf } : {},
  })
  expect(response.status(), await response.text()).toBe(201)
  return user
}

/**
 * Drop-in replacement for Playwright's `test`: every test starts logged in as its own brand-new user,
 * so tests are isolated from each other and never see anyone else's books.
 */
export const test = base.extend<{ user: TestUser }>({
  user: [
    async ({ page }, use) => {
      await use(await registerViaApi(page))
    },
    { auto: true },
  ],
})
