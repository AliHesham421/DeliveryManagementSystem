import { useEffect, useState } from 'react'
import {
    getBusinessRatings,
    getBusinessSales,
    getBusinessFeedback
} from './adminReportsApi'

export default function BusinessReports() {

    const [businesses, setBusinesses] = useState([])
    const [sales, setSales] = useState([])
    const [feedback, setFeedback] = useState(null)

    const [businessId, setBusinessId] = useState('')
    const [fromDate, setFromDate] = useState('')
    const [toDate, setToDate] = useState('')

    const [loading, setLoading] = useState(true)
    const [searching, setSearching] = useState(false)
    const [searched, setSearched] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {

        let active = true

        getBusinessRatings()
            .then(data => {
                if (active) setBusinesses(data)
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
        setSales([])
        setFeedback(null)
        setSearched(false)

        if (fromDate > toDate) {
            setError('Start date must be before or equal to end date.')
            return
        }

        setSearching(true)

        try {

            const [salesData, feedbackData] = await Promise.all([
                getBusinessSales(businessId, fromDate, toDate),
                getBusinessFeedback(businessId)
            ])

            setSales(salesData)
            setFeedback(feedbackData)
            setSearched(true)

        } catch (err) {

            setError(err.message)

        } finally {

            setSearching(false)
        }
    }

    function money(value) {

        if (value == null) return 'N/A'

        return Number(value).toFixed(2) + ' EGP'
    }

    function rating(value) {

        if (value == null) return 'Not rated'

        return Number(value).toFixed(2) + ' / 5'
    }

    const totalUnits = sales.reduce(
        (sum, row) => sum + Number(row.unitsSold), 0
    )

    const totalRevenue = sales.reduce(
        (sum, row) => sum + Number(row.revenuePerProduct), 0
    )

    const ratingDistribution = feedback ? [
        { stars: 5, count: feedback.fiveStar },
        { stars: 4, count: feedback.fourStar },
        { stars: 3, count: feedback.threeStar },
        { stars: 2, count: feedback.twoStar },
        { stars: 1, count: feedback.oneStar }
    ] : []

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">
                <div>
                    <h1>Business Reports</h1>
                    <p>Monitor business sales and customer satisfaction.</p>
                </div>
            </div>

            {error && (
                <div className="admin-error">{error}</div>
            )}

            {loading ? (

                <p>Loading businesses...</p>

            ) : (

                <>

                    <div className="admin-table-container">

                        <h2>Business Ratings Summary</h2>

                        <table className="admin-table">

                            <thead>
                            <tr>
                                <th>Business ID</th>
                                <th>Business Name</th>
                                <th>Average Rating</th>
                                <th>Number of Ratings</th>
                            </tr>
                            </thead>

                            <tbody>

                            {businesses.map(business => (

                                <tr key={business.businessId}>

                                    <td>{business.businessId}</td>

                                    <td>{business.businessName}</td>

                                    <td>

                                        {business.avgRating == null ? (

                                            'Not rated'

                                        ) : (

                                            <span className="admin-rating">
                                                    ★ {rating(business.avgRating)}
                                                </span>

                                        )}

                                    </td>

                                    <td>{business.ratingsCount}</td>

                                </tr>

                            ))}

                            </tbody>

                        </table>

                        {businesses.length === 0 && !error && (
                            <p>No businesses found.</p>
                        )}

                    </div>

                    <div className="admin-table-container">

                        <h2>Generate Business Report</h2>

                        <form
                            className="admin-form"
                            onSubmit={generateReport}
                        >

                            <label>
                                Business

                                <select
                                    value={businessId}
                                    onChange={e =>
                                        setBusinessId(e.target.value)
                                    }
                                    required
                                    disabled={searching}
                                >

                                    <option value="">
                                        Select a business
                                    </option>

                                    {businesses.map(business => (

                                        <option
                                            key={business.businessId}
                                            value={business.businessId}
                                        >
                                            {business.businessName}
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
                                    disabled={searching}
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
                                    disabled={searching}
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

                        <>

                            <div className="admin-stats-grid admin-report-stats">

                                <div className="admin-stat-card">
                                    <span>Units Sold</span>
                                    <h2>{totalUnits}</h2>
                                    <p>Within selected date range</p>
                                </div>

                                <div className="admin-stat-card">
                                    <span>Sales Revenue</span>
                                    <h2>{money(totalRevenue)}</h2>
                                    <p>Within selected date range</p>
                                </div>

                                <div className="admin-stat-card">
                                    <span>Average Rating</span>
                                    <h2>{rating(feedback.avgRating)}</h2>
                                    <p>All-time customer rating</p>
                                </div>

                                <div className="admin-stat-card">
                                    <span>Total Feedback</span>
                                    <h2>{feedback.numberOfFeedbacks}</h2>
                                    <p>All-time customer feedback</p>
                                </div>

                            </div>

                            <div className="admin-table-container">

                                <h2>Business Sales Report</h2>

                                {sales.length === 0 ? (

                                    <p>No sales found for this period.</p>

                                ) : (

                                    <table className="admin-table">

                                        <thead>
                                        <tr>
                                            <th>Product ID</th>
                                            <th>Product Name</th>
                                            <th>Units Sold</th>
                                            <th>Revenue</th>
                                        </tr>
                                        </thead>

                                        <tbody>

                                        {sales.map(row => (

                                            <tr key={row.productId}>

                                                <td>{row.productId}</td>

                                                <td>{row.productName}</td>

                                                <td>{row.unitsSold}</td>

                                                <td>
                                                    {money(row.revenuePerProduct)}
                                                </td>

                                            </tr>

                                        ))}

                                        </tbody>

                                        <tfoot>

                                        <tr>
                                            <td colSpan="2">Total</td>
                                            <td>{totalUnits}</td>
                                            <td>{money(totalRevenue)}</td>
                                        </tr>

                                        </tfoot>

                                    </table>

                                )}

                            </div>

                            <div className="admin-table-container">

                                <h2>Customer Feedback Overview</h2>

                                <p>All-time rating distribution</p>

                                {ratingDistribution.map(item => (

                                    <div
                                        className="admin-feedback-row"
                                        key={item.stars}
                                    >

                                        <span>{item.stars} ★</span>

                                        <div className="admin-feedback-track">

                                            <div
                                                className="admin-feedback-fill"
                                                style={{
                                                    width: feedback.numberOfFeedbacks > 0
                                                        ? `${item.count / feedback.numberOfFeedbacks * 100}%`
                                                        : '0%'
                                                }}
                                            />

                                        </div>

                                        <span>{item.count}</span>

                                    </div>

                                ))}

                            </div>

                        </>

                    )}

                </>

            )}

        </div>
    )
}