// Member 5 - small helpers for the browsing / orders pages.
// Same idea as apiRequest in App.jsx: send the session cookie, read JSON,
// and throw an Error with the backend's message when something fails.

export async function api(url, options = {}) {
  let response
  try {
    response = await fetch(url, {
      credentials: 'include',
      ...options,
      headers: options.body ? { 'Content-Type': 'application/json' } : {},
    })
  } catch {
    throw new Error('We could not reach the server. Make sure the backend is running, then try again.')
  }

  const text = await response.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = null
  }

  if (!response.ok) {
    const error = new Error(data?.message || `Something went wrong (HTTP ${response.status}). Please try again.`)
    error.status = response.status
    throw error
  }
  return data
}

export function post(url, body = {}) {
  return api(url, { method: 'POST', body: JSON.stringify(body) })
}

export function money(value) {
  return new Intl.NumberFormat('en-EG', { style: 'currency', currency: 'EGP' }).format(Number(value || 0))
}

export function ratingText(avgRating, ratingsCount) {
  if (!ratingsCount) return 'No ratings yet'
  const count = ratingsCount === 1 ? '1 rating' : `${ratingsCount} ratings`
  return `★ ${Number(avgRating).toFixed(1)} / 5 (${count})`
}
