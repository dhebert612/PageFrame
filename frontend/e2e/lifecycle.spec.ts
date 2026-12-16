import { expect, test } from '@playwright/test'
import { addBook, uniqueTitle } from './helpers'

// Your turn: write these two, using shelf.spec.ts as the example.
// Everything you need is in helpers.ts and the locators used there.

test.describe('dropping and removing', () => {
  test('dropping a book marks it Dropped and offers Try again', async ({ page }) => {
    const card = await addBook(page, uniqueTitle())

    // TODO: click the Drop button on the card
    // TODO: expect the card to show the "Dropped" status (exact text)
    // TODO: expect a "Try again" button to be visible
  })

  test('removing a book takes it off the shelf', async ({ page }) => {
    const card = await addBook(page, uniqueTitle())

    // TODO: click Remove, then confirm with "Yes, remove"
    // TODO: expect the card to be gone (toBeHidden or toHaveCount(0))
  })
})
