import test from 'node:test'
import assert from 'node:assert/strict'
import { readFile } from 'node:fs/promises'

test('keeps the global navbar visible after drilling into a city', async () => {
  const source = await readFile(new URL('./Cities.vue', import.meta.url), 'utf8')

  assert.doesNotMatch(source, /navbarControl\.hide\(\)/)
})

test('uses the global navbar as the only city navigation surface', async () => {
  const [citiesSource, navbarSource, appSource] = await Promise.all([
    readFile(new URL('./Cities.vue', import.meta.url), 'utf8'),
    readFile(new URL('../components/Navbar.vue', import.meta.url), 'utf8'),
    readFile(new URL('../App.vue', import.meta.url), 'utf8')
  ])

  assert.doesNotMatch(citiesSource, /class="map-controls"/)
  assert.match(citiesSource, /navbarControl\??\.enterCityMode/)
  assert.match(citiesSource, /navbarControl\??\.exitCityMode/)
  assert.match(navbarSource, /cityMode/)
  assert.match(navbarSource, /city-nav/)
  assert.match(appSource, /:city-mode="navbarCityMode"/)
})

test('crossfades between separate global and city navbars', async () => {
  const navbarSource = await readFile(new URL('../components/Navbar.vue', import.meta.url), 'utf8')

  assert.match(navbarSource, /<transition[^>]+mode="out-in"/)
  assert.match(navbarSource, /<nav[^>]+key="global-navbar"/)
  assert.match(navbarSource, /<nav[^>]+key="city-navbar"/)
  assert.match(navbarSource, /\.navbar-switch-enter-active/)
  assert.match(navbarSource, /\.navbar-switch-leave-active/)
})

test('renders the city navbar as an inset floating card', async () => {
  const navbarSource = await readFile(new URL('../components/Navbar.vue', import.meta.url), 'utf8')

  assert.match(navbarSource, /\.city-navbar\s*\{[^}]*top:\s*12px/s)
  assert.match(navbarSource, /\.city-navbar\s*\{[^}]*left:\s*16px/s)
  assert.match(navbarSource, /\.city-navbar\s*\{[^}]*right:\s*16px/s)
  assert.match(navbarSource, /\.city-navbar\s*\{[^}]*max-width:\s*1680px/s)
  assert.match(navbarSource, /\.city-navbar\s*\{[^}]*border-radius:\s*16px/s)
})

test('aligns the city navigation, spot list, and preview to one card grid', async () => {
  const [citiesSource, navbarSource] = await Promise.all([
    readFile(new URL('./Cities.vue', import.meta.url), 'utf8'),
    readFile(new URL('../components/Navbar.vue', import.meta.url), 'utf8')
  ])

  assert.match(navbarSource, /\.city-navbar\s*\{[^}]*max-width:\s*1680px/s)
  assert.match(citiesSource, /--city-card-edge:\s*max\(16px,\s*calc\(\(100vw - 1680px\) \/ 2\)\)/)
  assert.match(citiesSource, /\.spots-dropdown\s*\{[^}]*right:\s*var\(--city-card-edge\)/s)
  assert.match(citiesSource, /\.spot-preview-card\s*\{[^}]*left:\s*var\(--city-card-edge\)/s)
  assert.match(citiesSource, /\.spots-dropdown,\s*\.spot-preview-card\s*\{/s)
})

test('centers the spot preview card vertically on desktop', async () => {
  const citiesSource = await readFile(new URL('./Cities.vue', import.meta.url), 'utf8')

  assert.match(citiesSource, /\.spot-preview-card\s*\{[^}]*top:\s*50%/s)
  assert.match(citiesSource, /\.spot-preview-card\s*\{[^}]*transform:\s*translateY\(-50%\)/s)
})
