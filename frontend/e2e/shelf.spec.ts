import { expect, test } from '@playwright/test'
import { addBook, uniqueTitle } from './helpers'

test.describe('shelf', () => {
  test('a new book lands on the shelf as Planned', async ({ page }) => {
    const title = uniqueTitle()

    const card = await addBook(page, title, 'Ursula K. Le Guin')

    await expect(card.getByText('Planned', { exact: true })).toBeVisible()
    await expect(card).toContainText('by Ursula K. Le Guin')
  })

  test('starting a book moves it to In progress', async ({ page }) => {
    const card = await addBook(page, uniqueTitle())

    await card.getByRole('button', { name: 'Start' }).click()

    await expect(card.getByText('In progress', { exact: true })).toBeVisible()
    await expect(card.getByRole('button', { name: 'Start' })).toBeHidden()
  })

  test('finishing a book pins it to the board with its rating and notes', async ({ page }) => {
    const title = uniqueTitle()
    const notes = `Loved it ${Date.now()}`
    const card = await addBook(page, title)
    await card.getByRole('button', { name: 'Start' }).click()

    // Finish dialog: 4 stars (= 8/10) and a note
    await card.getByRole('button', { name: 'Finish' }).click()
    const dialog = page.getByRole('dialog')
    await dialog.getByRole('button', { name: '4 stars', exact: true }).click()
    await dialog.getByLabel('Notes').fill(notes)
    await dialog.getByRole('button', { name: 'Pin it to the board' }).click()
    await expect(dialog).toBeHidden()

    await expect(card.getByText('Finished', { exact: true })).toBeVisible()

    // It shows up on the pinboard, and flipping the card reveals the review
    await page.getByRole('link', { name: 'Pinboard' }).click()
    const pin = page.getByRole('button', { name: new RegExp(`^${title} —`) })
    await expect(pin).toHaveAttribute('aria-pressed', 'false')

    await pin.click()

    await expect(pin).toHaveAttribute('aria-pressed', 'true')
    await expect(pin).toContainText('4 / 5')
    await expect(pin).toContainText(notes)
  })
})
