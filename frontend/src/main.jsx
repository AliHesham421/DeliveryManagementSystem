import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.jsx'
import AdminReportsArea from './pages/admin-reports/AdminReportsArea.jsx'

const path = window.location.pathname

const isAdminReports =
    path === '/admin/reports' ||
    path.startsWith('/admin/reports/')

createRoot(document.getElementById('root')).render(
    <StrictMode>
        {isAdminReports ? <AdminReportsArea /> : <App />}
    </StrictMode>,
)