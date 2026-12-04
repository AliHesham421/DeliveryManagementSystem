import { useEffect, useRef, useState } from 'react'

async function request(path, options = {}) {
    let response
    try {
        response = await fetch('/api/admin/governance' + path, {
            credentials: 'same-origin', cache: 'no-store', ...options,
            headers: options.body ? { 'Content-Type': 'application/json' } : undefined
        })
    } catch (error) {
        if (error.name === 'AbortError') throw error
        throw new Error('Unable to reach the server. Refresh and try again.')
    }
    if (response.status === 401) {
        window.location.replace('/admin/reports')
        throw new Error('Your session has ended. Sign in again.')
    }
    const data = await response.json().catch(() => null)
    if (!response.ok || data === null) throw new Error(data?.message || 'Unable to reach the server. Refresh and try again.')
    return data
}

export function useGovernance(...paths) {
    const key = JSON.stringify(paths)
    const [version, setVersion] = useState(0)
    const [result, setResult] = useState(null)
    const [feedback, setFeedback] = useState({})
    const [saving, setSaving] = useState(false)
    const locked = useRef(false)

    useEffect(() => {
        const controller = new AbortController()
        Promise.all(JSON.parse(key).map(path => request(path, { signal: controller.signal })))
            .then(data => { if (!controller.signal.aborted) setResult({ key, version, data }) })
            .catch(error => { if (!controller.signal.aborted) setResult({ key, version, error: error.message }) })
        return () => controller.abort()
    }, [key, version])

    const current = result?.key === key && result.version === version ? result : null
    const refresh = () => setVersion(value => value + 1)

    async function save(path, body, success, method = 'POST') {
        if (locked.current || !current?.data) return false
        locked.current = true
        setSaving(true)
        setFeedback({})
        try {
            const data = await request(path, { method, body: body === undefined ? undefined : JSON.stringify(body) })
            setFeedback({ success: success || data.message })
            refresh()
            return true
        } catch (error) {
            setFeedback({ error: error.message })
            return false
        } finally {
            locked.current = false
            setSaving(false)
        }
    }

    return { data: current?.data || [], loading: !current, error: current?.error, feedback, saving, refresh, save }
}

export function today() {
    const now = new Date()
    const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000)
    return local.toISOString().slice(0, 10)
}
