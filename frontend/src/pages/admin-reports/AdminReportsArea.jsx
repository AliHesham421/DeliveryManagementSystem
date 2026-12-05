import { useState } from 'react'
import AdminDashboard from './AdminDashboard.jsx'
import './AdminReports.css'
import FinancialReconciliation from './FinancialReconciliation.jsx'
import ZoneManagement from './ZoneManagement.jsx'
import ZoneComparison from './ZoneComparison.jsx'
import RevenueReports from './RevenueReports.jsx'
import RiderReports from './RiderReports.jsx'
import ProductReports from './ProductReports.jsx'
import BusinessReports from './BusinessReports.jsx'

export default function AdminReportsArea({ initialPage = 'Dashboard', canManageZones = false }) {

    const [activePage, setActivePage] = useState(initialPage)

    const pages = [
        'Dashboard',
        'Financial Reconciliation',
        'Zone Management',
        'Zone Comparison',
        'Revenue Reports',
        'Rider Reports',
        'Product Reports',
        'Business Reports'
    ]

    function renderPage() {

        switch (activePage) {

            case 'Dashboard':
                return <AdminDashboard />

            case 'Financial Reconciliation':
                return <FinancialReconciliation />

            case 'Zone Management':
                return <ZoneManagement canManageZones={canManageZones} />

            case 'Zone Comparison':
                return <ZoneComparison />

            case 'Revenue Reports':
                return <RevenueReports />

            case 'Rider Reports':
                return <RiderReports />

            case 'Product Reports':
                return <ProductReports />

            case 'Business Reports':
                return <BusinessReports />

            default:
                return <AdminDashboard />
        }
    }

    return (

        <div className="admin-layout">

            <aside className="admin-sidebar">

                <div className="admin-logo">
                    <h2>LocalLoop</h2>
                    <span>ADMIN PORTAL</span>
                </div>

                <nav className="admin-navigation">

                    {pages.map(page => (

                        <button
                            key={page}
                            type="button"
                            className={
                                activePage === page
                                    ? 'admin-nav-active'
                                    : ''
                            }
                            onClick={() => setActivePage(page)}
                        >
                            {page}
                        </button>

                    ))}

                </nav>

                <div className="admin-sidebar-footer">
                    <strong>Administration</strong>
                    <p>Zones and Reports</p>
                </div>

            </aside>

            <div className="admin-main">

                <header className="admin-header">
                    <span>Administration Portal</span>
                    <strong>Zones & Reports</strong>
                </header>

                <main>
                    {renderPage()}
                </main>

            </div>

        </div>
    )
}
