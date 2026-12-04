import { useState } from 'react'
import { getDailyRevenue } from './adminReportsApi'

export default function RevenueReports() {

    const [date, setDate] = useState('')
    const [rows, setRows] = useState([])

    const [loading, setLoading] = useState(false)
    const [searched, setSearched] = useState(false)
    const [error, setError] = useState('')

    async function generateReport(event) {

        event.preventDefault()

        setLoading(true)
        setError('')
        setRows([])
        setSearched(false)

        try {

            const data = await getDailyRevenue(date)

            setRows(data)
            setSearched(true)

        } catch (err) {

            setError(err.message)

        } finally {

            setLoading(false)
        }
    }

    function money(value) {

        if (value == null) return 'N/A'

        return Number(value).toFixed(2) + ' EGP'
    }

    const totalSales = rows.reduce(
        (sum, row) => sum + Number(row.grossSales || 0), 0
    )

    const totalFees = rows.reduce(
        (sum, row) => sum + Number(row.deliveryFees || 0), 0
    )

    const totalCommission = rows.reduce(
        (sum, row) => sum + Number(row.platformCommission || 0), 0
    )

    const totalSuborders = rows.reduce(
        (sum, row) => sum + Number(row.numberOfSuborders || 0), 0
    )

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">
                <div>
                    <h1>Revenue Reports</h1>
                    <p>Monitor daily sales, delivery fees and platform commissions.</p>
                </div>
            </div>

            {error && (
                <div className="admin-error">{error}</div>
            )}

            <div className="admin-table-container">

                <h2>Generate Daily Revenue Report</h2>

                <form
                    className="admin-form"
                    onSubmit={generateReport}
                >

                    <label>
                        Report Date

                        <input
                            type="date"
                            value={date}
                            onChange={e => setDate(e.target.value)}
                            required
                            disabled={loading}
                        />

                    </label>

                    <button
                        className="admin-button"
                        type="submit"
                        disabled={loading}
                    >
                        {loading ? 'Loading...' : 'Generate Report'}
                    </button>

                </form>

            </div>

            {searched && (

                <>

                    <div className="admin-stats-grid admin-report-stats">

                        <div className="admin-stat-card">
                            <span>Gross Sales</span>
                            <h2>{money(totalSales)}</h2>
                            <p>Total product sales</p>
                        </div>

                        <div className="admin-stat-card">
                            <span>Delivery Fees</span>
                            <h2>{money(totalFees)}</h2>
                            <p>Total reported delivery fees</p>
                        </div>

                        <div className="admin-stat-card">
                            <span>Platform Commission</span>
                            <h2>{money(totalCommission)}</h2>
                            <p>Calculated platform commission</p>
                        </div>

                        <div className="admin-stat-card">
                            <span>Total Suborders</span>
                            <h2>{totalSuborders}</h2>
                            <p>Suborders included in the report</p>
                        </div>

                    </div>

                    <div className="admin-table-container">

                        <h2>Daily Revenue Breakdown</h2>

                        {rows.length === 0 ? (

                            <p>No revenue records found for this date.</p>

                        ) : (

                            <table className="admin-table">

                                <thead>
                                <tr>
                                    <th>Zone</th>
                                    <th>Business Type</th>
                                    <th>Suborders</th>
                                    <th>Gross Sales</th>
                                    <th>Delivery Fees</th>
                                    <th>Commission</th>
                                </tr>
                                </thead>

                                <tbody>

                                {rows.map(row => (

                                    <tr key={`${row.zoneName}-${row.businessType}`}>

                                        <td>{row.zoneName}</td>

                                        <td>{row.businessType}</td>

                                        <td>{row.numberOfSuborders}</td>

                                        <td>{money(row.grossSales)}</td>

                                        <td>{money(row.deliveryFees)}</td>

                                        <td>{money(row.platformCommission)}</td>

                                    </tr>

                                ))}

                                </tbody>

                                <tfoot>

                                <tr>
                                    <td colSpan="2">Total</td>
                                    <td>{totalSuborders}</td>
                                    <td>{money(totalSales)}</td>
                                    <td>{money(totalFees)}</td>
                                    <td>{money(totalCommission)}</td>
                                </tr>

                                </tfoot>

                            </table>

                        )}

                    </div>

                </>

            )}

        </div>
    )
}