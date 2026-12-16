import { expect, type Locator, type Page } from '@playwright/test'

/**
 * Every test makes its own book with a unique title, so tests can run
 * in parallel and never trip over each other's data.
 */
export function uniqueTitle(prefix = 'E2E Book'): string {
  return `${prefix} ${Date.now()}-${Math.floor(Math.random() * 1000)}`
}

/** Adds a book through the UI and returns its card on the shelf. */
export async function addBook(page: Page, title: string, author = 'Test Author'): Promise<Locator> {
  await page.goto('/books/new')
  await page.getByLabel('Title').fill(title)
  await page.getByLabel('Authors').fill(author)
  await page.getByRole('button', { name: 'Add to shelf' }).click()

  await expect(page).toHaveURL(/\/entries$/)
  const card = shelfCard(page, title)
  await expect(card).toBeVisible()
  return card
}

/** The card on the shelf for one title. */
export function shelfCard(page: Page, title: string): Locator {
  return page.getByRole('listitem').filter({ hasText: title })
}
