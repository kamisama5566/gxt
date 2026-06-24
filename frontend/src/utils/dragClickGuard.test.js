import test from 'node:test'
import assert from 'node:assert/strict'

import { createDragClickGuard } from './dragClickGuard.js'

test('suppresses the click emitted after dragging beyond the threshold', () => {
  const guard = createDragClickGuard(6)

  guard.pointerDown(100, 100)
  guard.pointerMove(108, 100)

  assert.equal(guard.shouldSuppressClick(), true)
  assert.equal(guard.shouldSuppressClick(), false)
})

test('allows a click when pointer movement stays within the threshold', () => {
  const guard = createDragClickGuard(6)

  guard.pointerDown(100, 100)
  guard.pointerMove(104, 103)

  assert.equal(guard.shouldSuppressClick(), false)
})
