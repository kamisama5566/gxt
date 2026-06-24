export function createDragClickGuard(threshold = 6) {
  const thresholdSquared = threshold * threshold
  let startX = 0
  let startY = 0
  let tracking = false
  let dragged = false

  return {
    pointerDown(x, y) {
      startX = x
      startY = y
      tracking = true
      dragged = false
    },

    pointerMove(x, y) {
      if (!tracking || dragged) return

      const deltaX = x - startX
      const deltaY = y - startY
      dragged = deltaX * deltaX + deltaY * deltaY > thresholdSquared
    },

    pointerCancel() {
      tracking = false
      dragged = false
    },

    shouldSuppressClick() {
      tracking = false
      const shouldSuppress = dragged
      dragged = false
      return shouldSuppress
    }
  }
}
