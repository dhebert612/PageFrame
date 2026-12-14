<template>
  <nav class="nav" aria-label="Main">
    <RouterLink to="/entries" class="brand">PageFrame</RouterLink>
    <div class="links">
      <RouterLink to="/entries" class="link">My Shelf</RouterLink>
      <RouterLink to="/pinboard" class="link">Pinboard</RouterLink>
    </div>
  </nav>
</template>

<style scoped>
.nav {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  max-width: 960px;
  margin: 0 auto;
  padding: 1.25rem 1.5rem 0;
}

.brand {
  font-family: var(--font-display);
  font-size: 1.35rem;
  font-weight: 700;
  color: var(--ink);
  text-decoration: none;
}

.links {
  display: flex;
  gap: 0.4rem;
}

.link {
  padding: 0.35rem 0.85rem;
  font-weight: 800;
  font-size: 0.9rem;
  color: var(--ink-soft);
  text-decoration: none;
  border-radius: 999px;
  transition: background 0.15s ease, color 0.15s ease;
}
.link:hover {
  color: var(--ink);
  background: var(--paper-deep);
}

/* RouterLink adds this class to the link for the current page */
.link.router-link-active {
  color: var(--ink);
  background: rgba(207, 155, 53, 0.3);
}
</style>
