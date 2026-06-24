const PREFIX = 'gx_cache:'

function storageKey(key) {
  return PREFIX + key
}

export function getCache(key) {
  try {
    const raw = sessionStorage.getItem(storageKey(key))
    if (!raw) return null
    const item = JSON.parse(raw)
    if (item.expiry && Date.now() > item.expiry) {
      sessionStorage.removeItem(storageKey(key))
      return null
    }
    return item.data
  } catch {
    return null
  }
}

export function setCache(key, data, ttlMs = 30 * 60 * 1000) {
  try {
    sessionStorage.setItem(storageKey(key), JSON.stringify({
      data,
      expiry: ttlMs ? Date.now() + ttlMs : null
    }))
  } catch {
    // sessionStorage full or unavailable — silently ignore
  }
}

export function hasCache(key) {
  return getCache(key) !== null
}

export function clearCache(key) {
  try {
    if (key) {
      sessionStorage.removeItem(storageKey(key))
    } else {
      const toRemove = []
      for (let i = 0; i < sessionStorage.length; i++) {
        const k = sessionStorage.key(i)
        if (k && k.startsWith(PREFIX)) toRemove.push(k)
      }
      toRemove.forEach(k => sessionStorage.removeItem(k))
    }
  } catch {
    // ignore
  }
}
