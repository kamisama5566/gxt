import test from 'node:test'
import assert from 'node:assert/strict'

const store = new Map()

globalThis.localStorage = {
  getItem(key) {
    return store.get(key) ?? null
  },
  setItem(key, value) {
    store.set(key, String(value))
  },
  removeItem(key) {
    store.delete(key)
  },
}

const { getAuthHeaders } = await import('./auth.js')

test('returns authorization header when token exists', () => {
  store.set('token', 'abc123')

  assert.deepEqual(getAuthHeaders(), {
    Authorization: 'Bearer abc123',
  })
})

test('returns empty headers when token is missing', () => {
  store.delete('token')

  assert.deepEqual(getAuthHeaders(), {})
})
