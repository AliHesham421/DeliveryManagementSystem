import { useEffect, useState } from 'react'
import {
    getZonePerformance,
    getBusinessesPerZone,
    getZoneOrders,
    getZones
} from './adminReportsApi'

export default function ZoneComparison() {

    const [performance, setPerformance] = useState([])
    const [businesses, setBusinesses] = useState([])
    const [zones, setZones] = useState([])
    const [orders, setOrders] = useState([])

    const [zoneId, setZoneId] = useState('')
    const [fromDate, setFromDate] = useState('')
    const [toDate, setToDate] = useState('')

    const [loading, setLoading] = useState(true)
    const [searching, setSearching] = useState(false)
    const [searched, setSearched] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {

        let active = true

        Promise.all([
            getZonePerformance(),
            getBusinessesPerZone(),
            getZones()
        ])
            .then(([performanceData, businessData, zoneData]) => {

                if (active) {
                    setPerformance(performanceData)
                    setBusinesses(businessData)
                    setZones(zoneData)
                }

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

    function businessCount(zoneId) {

        const zone = businesses.find(
            item => item.zoneId === zoneId
        )

        return zone ? zone.businessCount : 'N/A'
    }

    function money(value) {

        if (value == null) return 'N/A'

        return Number(value).toFixed(2) + ' EGP'
    }

    async function searchOrders(event) {

        event.preventDefault()

        setError('')
        setOrders([])
        setSearched(false)

        if (fromDate > toDate) {
            setError('Start date must be before or equal to end date.')
            return
        }

        setSearching(true)

        try {

            const data = await getZoneOrders(
                zoneId,
                fromDate,
                toDate
            )

            setOrders(data)
            setSearched(true)

        } catch (err) {

            setError(err.message)

        } finally {

            setSearching(false)
        }
    }

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">
                <div>
                    <h1>Zone Comparison</h1>
                    <p>Compare delivery and business performance across zones.</p>
                </div>
            </div>

            {error && (
                <div className="admin-error">{error}</div>
            )}

            {loading ? (

                <p>Loading zone information...</p>

            ) : (

                <>

                    <div className="admin-table-container">

                        <h2>Zone Performance</h2>

                        <table className="admin-table">

                            <thead>
                            <tr>
                                <th>Zone ID</th>
                                <th>Zone Name</th>
                                <th>Completed Deliveries</th>
                                <th>Average Delivery Time</th>
                                <th>Businesses</th>
                            </tr>
                            </thead>

                            <tbody>

                            {performance.map(zone => (

                                <tr key={zone.zoneId}>

                                    <td>{zone.zoneId}</td>

                                    <td>{zone.zoneName}</td>

                                    <td>{zone.deliveryCount}</td>

                                    <td>
                                        {zone.avgTrackingTime == null
                                            ? 'N/A'
                                            : zone.avgTrackingTime + ' min'}
                                    </td>

                                    <td>
                                        {businessCount(zone.zoneId)}
                                    </td>

                                </tr>

                            ))}

                            </tbody>

                        </table>

                    </div>

                    <div className="admin-table-container">

                        <h2>Zone Order Report</h2>

                        <form
                            className="admin-form"
                            onSubmit={searchOrders}
                        >

                            <label>
                                Delivery Zone

                                <select
                                    value={zoneId}
                                    onChange={e =>
                                        setZoneId(e.target.value)
                                    }
                                    required
                                >

                                    <option value="">
                                        Select a zone
                                    </option>

                                    {zones.map(zone => (

                                        <option
                                            key={zone.zoneId}
                                            value={zone.zoneId}
                                        >
                                            {zone.zoneName}
                                        </option>

                                    ))}

                                </select>

                            </label>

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

                            <h2>Order Report Results</h2>

                            {orders.length === 0 ? (

                                <p>No orders found for this period.</p>

                            ) : (

                                <table className="admin-table">

                                    <thead>
                                    <tr>
                                        <th>Zone Name</th>
                                        <th>Number of Orders</th>
                                        <th>Average Order Total</th>
                                        <th>Platform Commission</th>
                                    </tr>
                                    </thead>

                                    <tbody>

                                    {orders.map(row => (

                                        <tr key={row.zoneId}>

                                            <td>{row.zoneName}</td>

                                            <td>
                                                {row.numberOfOrders}
                                            </td>

                                            <td>
                                                {money(row.avgOrderTotal)}
                                            </td>

                                            <td>
                                                {money(row.platformCommission)}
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