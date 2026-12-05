import { useState } from 'react'
import { getZoneComparison } from './adminReportsApi'

export default function ZoneComparison() {
    const [fromDate, setFromDate] = useState('')
    const [toDate, setToDate] = useState('')
    const [report, setReport] = useState(null)
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    async function loadReport(event) {
        event.preventDefault()
        setError('')
        setReport(null)
        if (fromDate > toDate) {
            setError('Start date must be on or before the end date.')
            return
        }

        setLoading(true)
        try {
            const rows = await getZoneComparison(fromDate, toDate)
            setReport({ fromDate, toDate, rows })
        } catch (error) {
            setError(error.message)
        } finally {
            setLoading(false)
        }
    }

    return <div className="admin-dashboard">
        <div className="admin-heading"><div>
            <h1>Zone Comparison</h1>
            <p>Compare business activity, orders, delivery speed and commission across zones.</p>
        </div></div>
        <div className="admin-table-container">
            <form className="admin-form" onSubmit={loadReport}>
                <label>From Date<input type="date" value={fromDate} onChange={event => setFromDate(event.target.value)} required /></label>
                <label>To Date<input type="date" value={toDate} onChange={event => setToDate(event.target.value)} required /></label>
                <button className="admin-button" disabled={loading}>{loading ? 'Loading…' : 'Compare Zones'}</button>
            </form>
        </div>
        {error && <p className="admin-error" role="alert">{error}</p>}
        {report && <div className="admin-table-container">
            <h2>{report.fromDate} to {report.toDate}</h2>
            {report.rows.length === 0 ? <p>No delivery zones are configured.</p> : <table className="admin-table">
                <thead><tr>
                    <th scope="col">Zone</th><th scope="col">Active Businesses Today</th>
                    <th scope="col">Businesses with Orders</th><th scope="col">Orders</th>
                    <th scope="col">Completed Deliveries</th><th scope="col">Average Delivery Time</th>
                    <th scope="col">Platform Commission</th>
                </tr></thead>
                <tbody>{report.rows.map(zone => <tr key={zone.zoneId}>
                    <th scope="row">{zone.zoneName}</th><td>{zone.activeBusinesses}</td>
                    <td>{zone.businessesWithOrders}</td><td>{zone.numberOfOrders}</td>
                    <td>{zone.deliveryCount}</td><td>{zone.avgTrackingTime == null ? '—' : zone.avgTrackingTime + ' min'}</td>
                    <td>{Number(zone.platformCommission).toFixed(2)} EGP</td>
                </tr>)}</tbody>
            </table>}
        </div>}
    </div>
}
