export async function roleRequest(path, options = {}) {
    const response = await fetch(`/api/role-access${path}`, {
        ...options,
        credentials: 'include',
        cache: 'no-store',
        headers: {
            ...(options.body ? { 'Content-Type': 'application/json' } : {}),
            ...options.headers,
        },
    })
    const data = await response.json().catch(() => ({}))
    if (!response.ok) {
        throw new Error(data.message || `Request failed (${response.status}).`)
    }
    return data
}
