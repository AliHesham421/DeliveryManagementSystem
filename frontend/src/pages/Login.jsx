import { useEffect, useState } from 'react'
import './Auth.css'

async function sendLoginRequest(credentials) {
  const response = await fetch('/api/customers/login', {
    method: 'POST',
    credentials: 'include',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(credentials),
  })
  const data = await response.json().catch(() => ({}))
  if (!response.ok || !data.success) {
    throw new Error(data.message || 'Unable to log in. Check your username and password.')
  }
  return data
}

export default function LoginPage({ onLogin, onRegister }) {
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [showPassword, setShowPassword] = useState(false)
  const [success, setSuccess] = useState(() => sessionStorage.getItem('localLoopRegistrationSuccess') || '')

  useEffect(() => {
    sessionStorage.removeItem('localLoopRegistrationSuccess')
  }, [])

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      const result = await sendLoginRequest(form)
      onLogin(Number(result.customerId))
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="auth-screen">
      <section className="auth-card">
        <div className="auth-brand"><span className="auth-brand-mark">L</span><div><strong>LocalLoop</strong><small>YOUR NEIGHBORHOOD, DELIVERED</small></div></div>
        <div className="auth-intro"><span className="auth-eyebrow">WELCOME BACK</span><h1>Sign in to your account</h1><p>Manage your profile, delivery addresses and orders in one place.</p></div>
        {success && <div className="auth-success" role="status">{success}</div>}
        {error && <div className="auth-error" role="alert">{error}</div>}
        <form className="auth-form" onSubmit={handleSubmit}>
          <label>Username<input autoComplete="username" value={form.username} onChange={event => setForm({ ...form, username: event.target.value })} placeholder="Enter your username" required /></label>
          <label>Password<div className="password-field"><input autoComplete="current-password" type={showPassword ? 'text' : 'password'} value={form.password} onChange={event => setForm({ ...form, password: event.target.value })} placeholder="Enter your password" required /><button type="button" onClick={() => setShowPassword(!showPassword)}>{showPassword ? 'Hide' : 'Show'}</button></div></label>
          <button className="auth-submit" type="submit" disabled={loading}>{loading ? 'Signing in...' : 'Sign In'}</button>
        </form>
        <div className="auth-divider"><span>NEW TO LOCALLOOP?</span></div>
        <button className="auth-secondary" type="button" onClick={onRegister}>Create a customer account</button>
        <p className="auth-footnote">Your customer account is protected by your sign-in session.</p>
      </section>
    </main>
  )
}
