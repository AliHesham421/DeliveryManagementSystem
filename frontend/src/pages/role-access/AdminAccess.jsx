import { useEffect, useState } from 'react'
import AdminGovernanceArea from '../admin-governance/AdminGovernanceArea.jsx'
import LoginPage from '../Login.jsx'
import { roleRequest } from './roleAccessApi.js'
import './RoleAccess.css'

export default function AdminAccess() {
    const [account, setAccount] = useState(null)
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    useEffect(() => {
        let active = true
        roleRequest('/session')
            .then(data => { if (active) setAccount(data) })
            .catch(err => { if (active) setError(err.message) })
        return () => { active = false }
    }, [])

    async function logout() {
        setBusy(true)
        setError('')
        try {
            await roleRequest('/logout', { method: 'POST' })
            localStorage.removeItem('customerId')
            window.location.replace('/login')
        } catch (err) {
            setError(err.message)
            setBusy(false)
        }
    }

    if (!account) {
        return <main className="role-status-screen" role="status">
            {error ? <><p>{error}</p><button onClick={() => window.location.reload()}>Retry</button></>
                : <p>Checking your session...</p>}
        </main>
    }

    if (account.accountType !== 'ADMIN') {
        return <LoginPage initialRole="admin" onLogin={id => {
            localStorage.setItem('customerId', String(id))
            window.location.replace('/')
        }} onRegister={() => window.location.assign('/register')} />
    }

    return <>
        <div className="role-admin-bar">
            <div><span className="role-tag">ADMIN</span> <strong>{account.adminName}</strong>
                <span className="role-admin-title">{account.adminRole}</span></div>
            <button type="button" onClick={logout} disabled={busy}>{busy ? 'Signing out...' : 'Logout / Switch account'}</button>
        </div>
        {error && <p className="role-inline-error" role="alert">{error}</p>}
        <AdminGovernanceArea account={account} />
    </>
}
