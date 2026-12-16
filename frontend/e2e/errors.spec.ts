import { expect, test } from '@playwright/test'
import { uniqueTitle } from './helpers'

test.describe('add book errors', () => {
  test('the form catches a missing title before calling the API', async ({ page }) => {
    await page.goto('/books/new')
    await page.getByLabel('Authors').fill('Someone')

    await page.getByRole('button', { name: 'Add to shelf' }).click()

    await expect(page.getByRole('alert')).toHaveText('Please add a title.')
    await expect(page).toHaveURL(/\/books\/new$/)
  })

  test("the backend's validation message is shown when it rejects the book", async ({ page }) => {
    // The form doesn't check page counts, so this reaches Spring's @Positive validation
    await page.goto('/books/new')
    await page.getByLabel('Title').fill(uniqueTitle())
    await page.getByLabel('Authors').fill('Someone')
    await page.getByLabel('Pages').fill('-5')

    await page.getByRole('button', { name: 'Add to shelf' }).click()

    await expect(page.getByRole('alert')).toHaveText('pageCount must be greater than 0')
    await expect(page).toHaveURL(/\/books\/new$/)
  })
})
