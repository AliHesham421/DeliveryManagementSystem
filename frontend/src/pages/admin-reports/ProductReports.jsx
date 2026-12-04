import { useEffect, useState } from 'react'
import { getTopSellingProducts } from './adminReportsApi'

export default function ProductReports() {

    const [products, setProducts] = useState([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    async function loadProducts() {

        setLoading(true)
        setError('')
        setProducts([])

        try {

            const data = await getTopSellingProducts()
            setProducts(data)

        } catch (err) {

            setError(err.message)

        } finally {

            setLoading(false)
        }
    }

    useEffect(() => {

        let active = true

        getTopSellingProducts()
            .then(data => {
                if (active) setProducts(data)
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

    const totalUnits = products.reduce(
        (sum, product) => sum + Number(product.unitsSold), 0
    )

    const totalRevenue = products.reduce(
        (sum, product) => sum + Number(product.totalRevenue), 0
    )

    return (

        <div className="admin-dashboard">

            <div className="admin-heading">

                <div>
                    <h1>Product Reports</h1>
                    <p>Monitor the best-selling products across LocalLoop.</p>
                </div>

                <button
                    className="admin-button"
                    onClick={loadProducts}
                    disabled={loading}
                >
                    Refresh
                </button>

            </div>

            {loading && <p>Loading products...</p>}

            {error && (
                <div className="admin-error">{error}</div>
            )}

            {!loading && !error && (

                <>

                    <div className="admin-stats-grid admin-report-stats">

                        <div className="admin-stat-card">
                            <span>Top Products</span>
                            <h2>{products.length}</h2>
                            <p>Products included in the ranking</p>
                        </div>

                        <div className="admin-stat-card">
                            <span>Units Sold</span>
                            <h2>{totalUnits}</h2>
                            <p>Units sold by ranked products</p>
                        </div>

                        <div className="admin-stat-card">
                            <span>Product Revenue</span>
                            <h2>{money(totalRevenue)}</h2>
                            <p>Revenue from ranked products</p>
                        </div>

                    </div>

                    <div className="admin-table-container">

                        <h2>Top 10 Best-Selling Products</h2>

                        {products.length === 0 ? (

                            <p>No product sales found.</p>

                        ) : (

                            <table className="admin-table">

                                <thead>
                                <tr>
                                    <th>Rank</th>
                                    <th>Product ID</th>
                                    <th>Product Name</th>
                                    <th>Business Name</th>
                                    <th>Business Type</th>
                                    <th>Units Sold</th>
                                    <th>Total Revenue</th>
                                </tr>
                                </thead>

                                <tbody>

                                {products.map((product, index) => (

                                    <tr key={product.productId}>

                                        <td>
                                                <span className={
                                                    index === 0
                                                        ? 'admin-rank admin-rank-first'
                                                        : 'admin-rank'
                                                }>
                                                    #{index + 1}
                                                </span>
                                        </td>

                                        <td>{product.productId}</td>

                                        <td>{product.productName}</td>

                                        <td>{product.businessName}</td>

                                        <td>
                                                <span className={
                                                    product.businessType === 'Restaurant'
                                                        ? 'admin-restaurant-tag'
                                                        : 'admin-pharmacy-tag'
                                                }>
                                                    {product.businessType}
                                                </span>
                                        </td>

                                        <td>{product.unitsSold}</td>

                                        <td>
                                            {money(product.totalRevenue)}
                                        </td>

                                    </tr>

                                ))}

                                </tbody>

                                <tfoot>

                                <tr>
                                    <td colSpan="5">Total</td>
                                    <td>{totalUnits}</td>
                                    <td>{money(totalRevenue)}</td>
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