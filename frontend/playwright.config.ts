import { defineConfig, devices } from '@playwright/test'

// The tests run against the full Docker stack (nginx → Spring → Postgres).
// Locally: `docker compose -f docker-compose.prod.yml up -d --build` from the repo root,
// then `npm run test:e2e`. Never point this at the NAS — the tests create real data.
export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  reporter: process.env.CI ? [['list'], ['html', { open: 'never' }]] : 'list',
  use: {
    baseURL: process.env.E2E_BASE_URL ?? 'http://localhost:8097',
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
})
