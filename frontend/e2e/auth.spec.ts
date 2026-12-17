// These tests manage logging in themselves, so they use Playwright's plain `test`.
import { expect, test } from '@playwright/test'
import { addBook, uniqueTitle } from './helpers'
import { newUser, registerViaApi } from './fixtures'


test.describe('accounts', () => {
  test('visitors are sent to the login page', async ({ page }) => {
    await page.goto('/pinboard')

    await expect(page).toHaveURL(/\/login\?redirect=(%2F|\/)pinboard$/)
    await expect(page.getByRole('heading', { name: 'Welcome back' })).toBeVisible()
  })

  test('signing up lands on an empty shelf, logged in', async ({ page }) => {
    const user = newUser()

    await page.goto('/register')
    await page.getByLabel('Your name').fill(user.displayName)
    await page.getByLabel('Email').fill(user.email)
    await page.getByLabel('Password').fill(user.password)
    await page.getByRole('button', { name: 'Create account' }).click()

    await expect(page).toHaveURL(/\/entries$/)
    await expect(page.getByText(`Hi, ${user.displayName}`)).toBeVisible()
    await expect(page.getByText('Your shelf is empty')).toBeVisible()
  })

  test('logging out and back in', async ({ page }) => {
    const user = await registerViaApi(page)
    await page.goto('/entries')

    await page.getByRole('button', { name: 'Log out' }).click()
    await expect(page).toHaveURL(/\/login$/)

    // The shelf is no longer reachable…
    await page.goto('/entries')
    await expect(page).toHaveURL(/\/login/)

    // …until logging in again
    await page.getByLabel('Email').fill(user.email)
    await page.getByLabel('Password').fill(user.password)
    await page.getByRole('button', { name: 'Log in' }).click()
    await expect(page).toHaveURL(/\/entries$/)
    await expect(page.getByText(`Hi, ${user.displayName}`)).toBeVisible()
  })

  test('a wrong password shows an error', async ({ page }) => {
    const user = await registerViaApi(page)
    await page.context().clearCookies()

    await page.goto('/login')
    await page.getByLabel('Email').fill(user.email)
    await page.getByLabel('Password').fill('not the password')
    await page.getByRole('button', { name: 'Log in' }).click()

    await expect(page.getByRole('alert')).toHaveText('Invalid email or password')
    await expect(page).toHaveURL(/\/login$/)
  })

  test("users never see each other's books", async ({ browser }) => {
    // Two separate browser contexts = two separate people with their own cookies
    const alice = await (await browser.newContext()).newPage()
    const bob = await (await browser.newContext()).newPage()
    await registerViaApi(alice)
    await registerViaApi(bob)

    const title = uniqueTitle("Alice's book")
    await addBook(alice, title)

    await bob.goto('/entries')
    await expect(bob.getByText('Your shelf is empty')).toBeVisible()
    await expect(bob.getByText(title)).toHaveCount(0)
  })
})
