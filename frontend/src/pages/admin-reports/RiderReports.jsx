import { useEffect, useState } from 'react'
import {
    getRiderPerformance,
    getTopRiders
} from './adminReportsApi'

export default function RiderReports() {

    const [riders, setRiders] = useState([])
    const [topRiders, setTopRiders] = useState([])

    const [fromDate, setFromDate] = useState('')
    const [toDate, setToDate] = useState('')

    const [loading, setLoading] = useState(true)
    const [searching, setSearching] = useState(false)
    const [searched, setSearched] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {

        let active = true

        getRiderPerformance()
            .then(data => {
                if (active) setRiders(data)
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

    async function generateReport(event) {

        event.preventDefault()

        setError('')
        setTopRiders([])
        setSearched(false)

        if (fromDate > toDate) {
            setError('Start date must be before or equal to end date.')
            return
        }

        setSearching(true)

        try {

            const data = await getTopRiders(
                fromDate,
                toDate
            )

            setTopRiders(data)
            setSearched(true)

        } catch (err) {

            setError(err.message)

        } finally {

            setSearching(false)
        }
    }

    const totalDeliveries = riders.reduce(
        (sum, rider) => sum + rider.completedDeliveries,
        0
    )

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">
                <div>
                    <h1>Rider Reports</h1>
                    <p>Monitor rider performance and delivery rankings.</p>
                </div>
            </div>

            {error && (
                <div className="admin-error">{error}</div>
            )}

            {loading ? (

                <p>Loading rider information...</p>

            ) : (

                <>

                    <div className="admin-stats-grid">

                        <div className="admin-stat-card">
                            <span>Total Riders</span>
                            <h2>{riders.length}</h2>
                            <p>Riders included in the report</p>
                        </div>

                        <div className="admin-stat-card">
                            <span>Completed Deliveries</span>
                            <h2>{totalDeliveries}</h2>
                            <p>Total completed rider deliveries</p>
                        </div>

                    </div>

                    <div className="admin-table-container">

                        <h2>Rider Performance Summary</h2>

                        <table className="admin-table">

                            <thead>
                            <tr>
                                <th>Rider ID</th>
                                <th>Rider Name</th>
                                <th>Zone</th>
                                <th>Completed Deliveries</th>
                                <th>Average Rating</th>
                            </tr>
                            </thead>

                            <tbody>

                            {riders.map(rider => (

                                <tr key={rider.riderId}>

                                    <td>{rider.riderId}</td>

                                    <td>{rider.riderName}</td>

                                    <td>{rider.zoneName}</td>

                                    <td>
                                        {rider.completedDeliveries}
                                    </td>

                                    <td>

                                        {rider.avgRating == null ? (

                                            'Not rated'

                                        ) : (

                                            <span className="admin-rating">
                                                    ★ {Number(rider.avgRating).toFixed(2)}
                                                </span>

                                        )}

                                    </td>

                                </tr>

                            ))}

                            </tbody>

                        </table>

                        {riders.length === 0 && !error && (
                            <p>No riders found.</p>
                        )}

                    </div>

                    <div className="admin-table-container">

                        <h2>Top 5 Riders</h2>

                        <form
                            className="admin-form"
                            onSubmit={generateReport}
                        >

                            <label>
                                From Date

                                <input
                                    type="date"
                                    value={fromDate}
                                    onChange={e =>
                                        setFromDate(e.target.value)
                                    }
                                    required
                                />

                            </label>

                            <label>
                                To Date

                                <input
                                    type="date"
                                    value={toDate}
                                    onChange={e =>
                                        setToDate(e.target.value)
                                    }
                                    required
                                />

                            </label>

                            <button
                                className="admin-button"
                                type="submit"
                                disabled={searching}
                            >
                                {searching
                                    ? 'Loading...'
                                    : 'Generate Report'}
                            </button>

                        </form>

                    </div>

                    {searched && (

                        <div className="admin-table-container">

                            <h2>Rider Rankings</h2>

                            {topRiders.length === 0 ? (

                                <p>No completed deliveries found for this period.</p>

                            ) : (

                                <table className="admin-table">

                                    <thead>
                                    <tr>
                                        <th>Rank</th>
                                        <th>Rider ID</th>
                                        <th>Rider Name</th>
                                        <th>Completed Deliveries</th>
                                    </tr>
                                    </thead>

                                    <tbody>

                                    {topRiders.map(rider => (

                                        <tr key={rider.riderId}>

                                            <td>
                                                    <span className={
                                                        rider.riderRank === 1
                                                            ? 'admin-rank admin-rank-first'
                                                            : 'admin-rank'
                                                    }>
                                                        #{rider.riderRank}
                                                    </span>
                                            </td>

                                            <td>{rider.riderId}</td>

                                            <td>{rider.riderName}</td>

                                            <td>
                                                {rider.completedDeliveryCount}
                                            </td>

                                        </tr>

                                    ))}

                                    </tbody>

                                </table>

                            )}

                        </div>

                    )}

                </>

            )}

        </div>
    )
}