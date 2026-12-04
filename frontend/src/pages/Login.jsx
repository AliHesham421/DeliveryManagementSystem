import { useEffect, useState } from 'react'
import { roleRequest } from './role-access/roleAccessApi.js'
import './Auth.css'
import './role-access/RoleAccess.css'

export default function LoginPage({ onLogin, onRegister, initialRole = 'customer' }) {
  const [role, setRole] = useState(initialRole)
  const [form, setForm] = useState({ username: '', password: '' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [showPassword, setShowPassword] = useState(false)
  const [success] = useState(() => sessionStorage.getItem('localLoopRegistrationSuccess') || '')
  const isAdmin = role === 'admin'

  useEffect(() => {
    sessionStorage.removeItem('localLoopRegistrationSuccess')
  }, [])

  function selectRole(nextRole) {
    setRole(nextRole)
    setError('')
    setForm({ username: '', password: '' })
    setShowPassword(false)
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      const result = await roleRequest(`/${role}/login`, {
        method: 'POST', body: JSON.stringify(form),
      })
      if (!result.success) throw new Error(result.message || 'Unable to log in.')
      if (isAdmin && result.accountType === 'ADMIN') {
        localStorage.removeItem('customerId')
        window.location.replace('/admin/reports')
      } else if (!isAdmin && result.accountType === 'CUSTOMER' && Number(result.customerId) > 0) {
        onLogin(Number(result.customerId))
      } else {
        throw new Error('Unexpected account type returned by the server.')
      }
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
        <div className="auth-intro">
          <span className="auth-eyebrow">WELCOME BACK</span>
          <h1>Sign in to your account</h1>
          <p>Choose the account type you want to sign in with.</p>
        </div>
        <div className="role-options" role="group" aria-label="Account type">
          <button type="button" aria-pressed={!isAdmin} disabled={loading} onClick={() => selectRole('customer')}>Customer</button>
          <button type="button" aria-pressed={isAdmin} disabled={loading} onClick={() => selectRole('admin')}>Admin</button>
        </div>
        {success && !isAdmin && <div className="auth-success" role="status">{success}</div>}
        {error && <div className="auth-error" role="alert">{error}</div>}
        <form className="auth-form" onSubmit={handleSubmit}>
          <label>Username<input autoComplete="username" value={form.username} maxLength={30} onChange={event => setForm({ ...form, username: event.target.value })} placeholder="Enter your username" required /></label>
          <label>Password<div className="password-field"><input autoComplete="current-password" type={showPassword ? 'text' : 'password'} value={form.password} maxLength={30} onChange={event => setForm({ ...form, password: event.target.value })} placeholder="Enter your password" required /><button type="button" onClick={() => setShowPassword(!showPassword)}>{showPassword ? 'Hide' : 'Show'}</button></div></label>
          <button className="auth-submit" type="submit" disabled={loading}>{loading ? 'Signing in...' : `Sign in as ${isAdmin ? 'Admin' : 'Customer'}`}</button>
        </form>
        {!isAdmin && <>
          <div className="auth-divider"><span>NEW TO LOCALLOOP?</span></div>
          <button className="auth-secondary" type="button" onClick={onRegister}>Create a customer account</button>
        </>}
        <p className="auth-footnote">{isAdmin ? 'Admin accounts are managed by the platform. No public admin registration.' : 'Your customer account is protected by your sign-in session.'}</p>
      </section>
    </main>
  )
}
