import { StrictMode, useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import AdminAccess from './pages/role-access/AdminAccess.jsx'
import { roleRequest } from './pages/role-access/roleAccessApi.js'

const path = window.location.pathname
const isAdminReports = path === '/admin/reports' || path.startsWith('/admin/reports/')

function CustomerEntry() {
    const [ready, setReady] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {
        let active = true
        roleRequest('/session').then(account => {
            if (!active) return
            if (account.accountType === 'ADMIN') {
                localStorage.removeItem('customerId')
                window.location.replace('/admin/reports')
                return
            }
            if (account.accountType === 'CUSTOMER' && Number(account.customerId) > 0) {
                localStorage.setItem('customerId', String(account.customerId))
            } else {
                localStorage.removeItem('customerId')
            }
            setReady(true)
        }).catch(err => { if (active) setError(err.message) })
        return () => { active = false }
    }, [])

    if (ready) return <App />
    return <main className="role-status-screen" role="status">
        {error ? <><p>{error}</p><button onClick={() => window.location.reload()}>Retry</button></>
            : <p>Checking your session...</p>}
    </main>
}

createRoot(document.getElementById('root')).render(
    <StrictMode>
        {isAdminReports ? <AdminAccess /> : <CustomerEntry />}
    </StrictMode>,
)
