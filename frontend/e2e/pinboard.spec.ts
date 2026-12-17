import { expect, test } from '@playwright/test'
import { addBook, uniqueTitle } from './helpers'

test.describe('pinboard filters', () => {
  test('filtering by type and searching narrows the board', async ({ page }) => {
    const title = uniqueTitle('Pinned Book')
    const card = await addBook(page, title, 'Filter Author')

    // Finish it straight from Planned
    await card.getByRole('button', { name: 'Finish' }).click()
    await page.getByRole('dialog').getByRole('button', { name: 'Pin it to the board' }).click()
    await expect(page.getByRole('dialog')).toBeHidden()

    await page.getByRole('link', { name: 'Pinboard' }).click()
    const pin = page.getByRole('button', { name: new RegExp(`^${title} —`) })
    await expect(pin).toBeVisible()

    // Movies only: the book disappears
    await page.getByRole('button', { name: 'Movies', exact: true }).click()
    await expect(pin).toBeHidden()

    // Books: it comes back
    await page.getByRole('button', { name: 'Books', exact: true }).click()
    await expect(pin).toBeVisible()

    // Search by author narrows to this book
    await page.getByRole('searchbox', { name: 'Search the board' }).fill('Filter Author')
    await expect(pin).toBeVisible()

    await page.getByRole('searchbox', { name: 'Search the board' }).fill('no book has this title')
    await expect(pin).toBeHidden()
    await page.getByRole('button', { name: 'Show everything' }).click()
    await expect(pin).toBeVisible()
  })
})
