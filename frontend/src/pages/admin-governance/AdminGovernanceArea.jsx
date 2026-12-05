import { useEffect, useState } from 'react'
import AdminDashboard from '../admin-reports/AdminDashboard'
import AdminReportsArea from '../admin-reports/AdminReportsArea'
import { getFinancialReconciliation } from '../admin-reports/adminReportsApi'
import AdminAccounts from './AdminAccounts'
import Blacklist from './Blacklist'
import { Businesses, PendingApprovals } from './Businesses'
import Vouchers from './Vouchers'
import './AdminGovernance.css'

function PlatformHome({ openReconciliation }) {
    const [summary, setSummary] = useState(null)
    useEffect(() => {
        let active = true
        getFinancialReconciliation()
            .then(rows => { if (active) setSummary({ count: rows.length }) })
            .catch(() => { if (active) setSummary({ error: true }) })
        return () => { active = false }
    }, [])
    return <>
        {summary?.count > 0 && <div className="gov-warning" role="alert">{summary.count} order(s) have mismatched totals. <button onClick={openReconciliation}>Review discrepancies</button></div>}
        {summary?.error && <div className="gov-warning" role="alert">Financial reconciliation could not be checked. <button onClick={openReconciliation}>Open reconciliation</button></div>}
        <AdminDashboard />
    </>
}

export default function AdminGovernanceArea({ account }) {
    const [page, setPage] = useState('Home')
    const [report, setReport] = useState('Dashboard')
    const superAdmin = account.adminRole === 'Super Admin'
    const pages = ['Home', 'Pending approvals', 'Businesses', 'Vouchers', 'Blacklist']
    if (superAdmin) pages.push('Admin accounts')
    if (account.canAccessReports) pages.push('Reports')
    function openReconciliation() {
        setReport('Financial Reconciliation')
        setPage('Reports')
    }
    return <div className="gov-shell">
        <nav className="gov-nav" aria-label="Admin portal">{pages.map(item =>
            <button key={item} aria-current={item === page ? 'page' : undefined} onClick={() => {
                if (item === 'Reports') setReport('Dashboard')
                setPage(item)
            }}>{item}</button>)}</nav>
        <main>
            {page === 'Home' && <section className="gov-home">
                <h1>Welcome, {account.adminName}</h1><p>{account.adminRole}{!superAdmin && ' · ' + (account.zoneName || 'No zone assigned')}</p>
                {account.canAccessReports && <PlatformHome openReconciliation={openReconciliation} />}
            </section>}
            {page === 'Pending approvals' && <PendingApprovals />}
            {page === 'Businesses' && <Businesses superAdmin={superAdmin} />}
            {page === 'Vouchers' && <Vouchers />}
            {page === 'Blacklist' && <Blacklist />}
            {page === 'Admin accounts' && superAdmin && <AdminAccounts />}
            {page === 'Reports' && account.canAccessReports && <AdminReportsArea initialPage={report} canManageZones={superAdmin} />}
        </main>
    </div>
}
