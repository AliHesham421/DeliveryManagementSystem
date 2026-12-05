const BASE_URL = '/api/admin/reports'

async function request(path, options = {}) {

    const response = await fetch(BASE_URL + path, {
        credentials: 'include',
        ...options,
        headers: {
            ...(options.body
                ? { 'Content-Type': 'application/json' }
                : {}),
            ...options.headers
        }
    })

    const text = await response.text()

    let data = null

    try {
        data = text ? JSON.parse(text) : null
    } catch {
        data = text
    }

    if (!response.ok) {

        const error = new Error(
            data?.message || `Request failed (${response.status})`
        )

        error.status = response.status

        throw error
    }

    return data
}

export function getPlatformHealth() {
    return request('/health')
}

export function getFinancialReconciliation() {
    return request('/reconciliation')
}

export function getZones() {
    return request('/zones')
}

export function createZone(zoneName, deliveryFee) {

    return request('/zones', {
        method: 'POST',
        body: JSON.stringify({
            zoneName,
            deliveryFee
        })
    })
}

export function updateZoneFee(zoneId, newFee) {

    return request(`/zones/${zoneId}/fee`, {
        method: 'PUT',
        body: JSON.stringify({ newFee })
    })
}

export function getZonePerformance() {
    return request('/zones/performance')
}

export function getZoneComparison(fromDate, toDate) {
    return request('/zones/comparison?' + new URLSearchParams({ fromDate, toDate }))
}

export function getBusinessesPerZone() {
    return request('/zones/businesses')
}

export function getZoneOrders(zoneId, fromDate, toDate) {

    return request(
        `/zones/orders?zoneId=${zoneId}&fromDate=${fromDate}&toDate=${toDate}`
    )
}

export function getDailyRevenue(date) {
    return request(`/revenue?date=${date}`)
}

export function getRiderPerformance() {
    return request('/riders/performance')
}

export function getTopRiders(fromDate, toDate) {

    return request(
        `/riders/top?fromDate=${fromDate}&toDate=${toDate}`
    )
}

export function getTopSellingProducts() {
    return request('/products/top-selling')
}

export function getBusinessRatings() {
    return request('/businesses/ratings')
}

export function getBusinessSales(businessId, fromDate, toDate) {

    return request(
        `/businesses/sales?businessId=${businessId}&fromDate=${fromDate}&toDate=${toDate}`
    )
}

export function getBusinessFeedback(businessId) {

    return request(
        `/businesses/feedback?businessId=${businessId}`
    )
}
