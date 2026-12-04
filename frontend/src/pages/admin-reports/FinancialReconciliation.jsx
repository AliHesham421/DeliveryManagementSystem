import { useEffect, useState } from 'react'
import { getFinancialReconciliation } from './adminReportsApi'

export default function FinancialReconciliation() {

    const [rows, setRows] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    async function loadReport() {

        setLoading(true)
        setError('')
        setRows([])

        try {
            const data = await getFinancialReconciliation()
            setRows(data)
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {

        let active = true

        getFinancialReconciliation()
            .then(data => {
                if (active) setRows(data)
            })
            .catch(err => {
                if (active) setError(err.message)
            })
            .finally(() => {
                if (active) setLoading(false)
            })

        return () => {
            active = false
        }

    }, [])

    function money(value) {
        if (value == null) return 'N/A'

        return Number(value).toFixed(2) + ' EGP'
    }

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">

                <div>
                    <h1>Financial Reconciliation</h1>
                    <p>Identify order and payment discrepancies.</p>
                </div>

                <button
                    className="admin-button"
                    onClick={loadReport}
                    disabled={loading}
                >
                    Refresh
                </button>

            </div>

            {loading && <p>Loading report...</p>}

            {error && (
                <div className="admin-error">{error}</div>
            )}

            {!loading && !error && (

                <>

                    <div className="admin-stat-card">
                        <span>Financial Discrepancies</span>
                        <h2>{rows.length}</h2>
                        <p>Orders requiring financial review</p>
                    </div>

                    <div className="admin-table-container">

                        <h2>Reconciliation Report</h2>

                        {rows.length === 0 ? (

                            <div className="admin-success">
                                No financial discrepancies found.
                            </div>

                        ) : (

                            <table className="admin-table">

                                <thead>
                                <tr>
                                    <th>Order ID</th>
                                    <th>Expected Total</th>
                                    <th>Order Total</th>
                                    <th>Payment Amount</th>
                                    <th>Status</th>
                                </tr>
                                </thead>

                                <tbody>

                                {rows.map(row => (

                                    <tr key={row.orderId}>
                                        <td>{row.orderId}</td>

                                        <td>
                                            {money(row.expectedTotal)}
                                        </td>

                                        <td>
                                            {money(row.orderTotal)}
                                        </td>

                                        <td>
                                            {money(row.paymentAmount)}
                                        </td>

                                        <td>
                                                <span className="admin-danger-tag">
                                                    Mismatch
                                                </span>
                                        </td>
                                    </tr>

                                ))}

                                </tbody>

                            </table>

                        )}

                    </div>

                </>

            )}

        </div>
    )
}