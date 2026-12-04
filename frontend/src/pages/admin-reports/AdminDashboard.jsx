import { useEffect, useState } from 'react'
import { getPlatformHealth } from './adminReportsApi'
import './AdminReports.css'

export default function AdminDashboard() {

    const [health, setHealth] = useState(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    async function loadHealth() {

        setLoading(true)
        setError('')
        setHealth(null)

        try {

            const data = await getPlatformHealth()

            setHealth(data)

        } catch (err) {

            setError(err.message)

        } finally {

            setLoading(false)
        }
    }

    useEffect(() => {

        let active = true

        getPlatformHealth()
            .then(data => {
                if (active) {
                    setHealth(data)
                }
            })
            .catch(err => {
                if (active) {
                    setError(err.message)
                }
            })
            .finally(() => {
                if (active) {
                    setLoading(false)
                }
            })

        return () => {
            active = false
        }

    }, [])

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">

                <div>
                    <h1>Platform Dashboard</h1>

                    <p>
                        Monitor LocalLoop's daily platform performance.
                    </p>
                </div>

                <button
                    className="admin-button"
                    onClick={loadHealth}
                    disabled={loading}
                >
                    Refresh
                </button>

            </div>

            {loading && <p>Loading dashboard...</p>}

            {error && (
                <div className="admin-error">
                    {error}
                </div>
            )}

            {!loading && health && (

                <div className="admin-stats-grid">

                    <div className="admin-stat-card">
                        <span>Active Businesses</span>
                        <h2>{health.activeBusinesses}</h2>
                        <p>Currently active businesses</p>
                    </div>

                    <div className="admin-stat-card">
                        <span>Available Riders</span>
                        <h2>{health.availableRiders}</h2>
                        <p>Ready for deliveries</p>
                    </div>

                    <div className="admin-stat-card">
                        <span>Today's Orders</span>
                        <h2>{health.ordersToday}</h2>
                        <p>Orders placed today</p>
                    </div>

                    <div className="admin-stat-card">
                        <span>Average Delivery Time</span>

                        <h2>
                            {health.avgDeliveryTimeToday == null
                                ? 'N/A'
                                : `${health.avgDeliveryTimeToday} min`}
                        </h2>

                        <p>Today's completed delivery timing</p>
                    </div>

                    <div className="admin-stat-card">
                        <span>Low Ratings Today</span>
                        <h2>{health.lowRatingsToday}</h2>
                        <p>Ratings of 2 stars or below</p>
                    </div>

                </div>
            )}

        </div>
    )
}