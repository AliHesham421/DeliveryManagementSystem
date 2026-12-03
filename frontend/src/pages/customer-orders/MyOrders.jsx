import { useEffect, useState } from 'react'
import { api, money } from './ordersApi.js'
import StatusTag from './StatusTag.jsx'

// 3.6 c) The list of my orders. "Track / details" opens one order.

export default function MyOrders({ customerId, onError, onOpenOrder, goToPage }) {
  const [orders, setOrders] = useState(null)

  useEffect(() => {
    api(`/api/customers/${customerId}/orders`).then(setOrders).catch(onError)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [customerId])

  return (
    <div className="profile-page">
      <div className="page-heading">
        <h1>My Orders</h1>
        <p className="page-description">Track your orders, cancel one that hasn't been picked up, or order it again.</p>
      </div>

      <section className="profile-section">
        {orders === null && <p className="co-muted">Loading your orders...</p>}

        {orders && orders.length === 0 && (
          <p className="form-note">
            You haven't ordered anything yet.{' '}
            <button type="button" className="co-link" onClick={() => goToPage('Find Businesses')}>Find a business</button> to get started.
          </p>
        )}

        {orders && orders.length > 0 && (
          <table className="co-table">
            <thead>
              <tr>
                <th>Order</th><th>Date</th><th>Zone</th><th>Status</th><th>Parts</th>
                <th>Discount</th><th>Total</th><th>Paid by</th><th>Refunded</th><th></th>
              </tr>
            </thead>
            <tbody>
              {orders.map(order => (
                <tr key={order.order_id}>
                  <td>#{order.order_id}</td>
                  <td>{order.order_date}</td>
                  <td>{order.zone_name}</td>
                  <td><StatusTag status={order.status} /></td>
                  <td>{order.number_of_suborders}</td>
                  <td>{money(order.discount_amount)}</td>
                  <td><strong>{money(order.total_amount)}</strong></td>
                  <td>{order.payment_method ?? '-'}</td>
                  <td>{Number(order.refunded_amount) > 0 ? money(order.refunded_amount) : '-'}</td>
                  <td><button type="button" className="co-link" onClick={() => onOpenOrder(order.order_id)}>Track / details</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  )
}
