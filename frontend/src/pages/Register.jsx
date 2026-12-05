import { useState } from 'react'
import './Auth.css'

export default function RegisterPage({ onGoToLogin }) {
  const [form, setForm] = useState({ firstName: '', middleName: '', lastName: '', username: '', password: '', email: '', phone: '', dob: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  function update(field, value) {
    setForm(current => ({ ...current, [field]: value }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    if (!/^\d{11}$/.test(form.phone)) {
      setError('Phone number must contain exactly 11 digits.')
      return
    }
    if (form.password.length > 30) {
      setError('Password cannot exceed 30 characters because of the database field limit.')
      return
    }
    if (form.dob && new Date(`${form.dob}T00:00:00`) > new Date()) {
      setError('Date of birth cannot be in the future.')
      return
    }

    setLoading(true)
    try {
      const response = await fetch('/api/customers/register', {
        method: 'POST',
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...form, middleName: form.middleName.trim() || null, dob: form.dob || null }),
      })
      if (response.status >= 500) {
        setError('Registration is temporarily unavailable. Try again in a moment.')
        return
      }
      const result = await response.json().catch(() => ({}))
      if (!response.ok || !result.success) {
        const messages = {
          '-1': 'Please check your details. One or more fields are invalid.',
          '-2': 'That username or email is already registered.',
        }
        throw new Error(result.message || messages[String(result.errorCode)] || 'Registration failed. Please check your information.')
      }
      sessionStorage.setItem('localLoopRegistrationSuccess', 'Your account was created. You can now sign in.')
      onGoToLogin()
    } catch (err) {
      setError(err instanceof TypeError ? 'Could not reach LocalLoop. Check your connection and try again.' : err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="auth-screen auth-register-screen">
      <section className="auth-card auth-register-card">
        <div className="auth-brand"><span className="auth-brand-mark">L</span><div><strong>LocalLoop</strong><small>YOUR NEIGHBORHOOD, DELIVERED</small></div></div>
        <div className="auth-intro"><span className="auth-eyebrow">JOIN LOCALLOOP</span><h1>Create your account</h1><p>Sign up to discover local businesses and manage your deliveries.</p></div>
        {error && <div className="auth-error" role="alert">{error}</div>}
        <form className="auth-form" onSubmit={handleSubmit}>
          <div className="auth-form-grid">
            <label>First name<input maxLength="30" value={form.firstName} onChange={e => update('firstName', e.target.value)} required /></label>
            <label>Middle name <span className="optional-label">Optional</span><input maxLength="30" value={form.middleName} onChange={e => update('middleName', e.target.value)} /></label>
            <label>Last name<input maxLength="30" value={form.lastName} onChange={e => update('lastName', e.target.value)} required /></label>
            <label>Username<input maxLength="30" autoComplete="username" value={form.username} onChange={e => update('username', e.target.value)} required /></label>
            <label>Email<input type="email" maxLength="100" autoComplete="email" value={form.email} onChange={e => update('email', e.target.value)} required /></label>
            <label>Phone number (11 digits)<input inputMode="numeric" maxLength="11" value={form.phone} onChange={e => update('phone', e.target.value.replace(/\D/g, ''))} placeholder="01XXXXXXXXX" required /></label>
            <label>Date of birth<input type="date" value={form.dob} onChange={e => update('dob', e.target.value)} /></label>
            <label>Password<input type="password" minLength="1" maxLength="30" autoComplete="new-password" value={form.password} onChange={e => update('password', e.target.value)} required /></label>
          </div>
          <button className="auth-submit" type="submit" disabled={loading}>{loading ? 'Creating account...' : 'Create Account'}</button>
        </form>
        <p className="auth-switch">Already have an account? <button type="button" onClick={onGoToLogin}>Sign in</button></p>
        <p className="auth-footnote">By creating an account, your details will be saved in the LocalLoop database.</p>
      </section>
    </main>
  )
}
