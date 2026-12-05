import { useCallback, useEffect, useState } from 'react'
import { api, money, post } from './ordersApi.js'
import StatusTag from './StatusTag.jsx'

// 3.6 c) Where is each part of my order, and when will it arrive?
// 3.6 d) Cancel (showing the refund first) or reorder to one of my addresses.
// 3.6 e) Feedback and rider rating for the delivered parts.

const STEPS = ['Placed', 'Assigned', 'Picked Up', 'Delivered']

function Progress({ status }) {
  if (status === 'Cancelled') return <p><span className="co-tag bad">This part was cancelled</span></p>
  const reached = STEPS.indexOf(status)
  return (
    <ol className="co-progress">
      {STEPS.map((step, index) => <li key={step} className={index <= reached ? 'done' : ''}>{step}</li>)}
    </ol>
  )
}

function Arrival({ part }) {
  if (part.status === 'Delivered') return <p className="co-muted">Delivered at {part.delivered_at}.</p>
  if (!part.eta) return null
  if (part.running_late) {
    return <div className="co-eta"><strong>Arriving any minute now</strong> <span className="co-muted">(it was expected at {part.eta})</span></div>
  }
  return (
    <div className="co-eta">
      <strong>Estimated arrival: {part.eta}</strong> (in about {part.minutes_left} min)
      <div className="co-muted">Based on {part.eta_based_on}.</div>
    </div>
  )
}

function FeedbackForm({ onSend }) {
  const [headline, setHeadline] = useState('')
  const [description, setDescription] = useState('')
  const [rating, setRating] = useState('')
  const [problem, setProblem] = useState('')

  function handleSubmit(event) {
    event.preventDefault()
    if (headline.trim() === '') {
      setProblem('Write a short headline.')
      return
    }
    if (rating === '') {
      setProblem('Choose a rating from 1 to 5 stars.')
      return
    }
    setProblem('')
    onSend({ headline: headline.trim(), description: description.trim(), rating: Number(rating) })
  }

  return (
    <form className="co-stack" onSubmit={handleSubmit}>
      <strong>Rate this business</strong>
      <input type="text" maxLength={100} placeholder="Headline, e.g. Hot and on time" value={headline} onChange={e => setHeadline(e.target.value)} />
      <textarea maxLength={500} rows={3} placeholder="Tell us more (optional)" value={description} onChange={e => setDescription(e.target.value)} />
      <select value={rating} onChange={e => setRating(e.target.value)}>
        <option value="">Your rating...</option>
        <option value="5">★★★★★ 5 - Excellent</option>
        <option value="4">★★★★ 4 - Good</option>
        <option value="3">★★★ 3 - OK</option>
        <option value="2">★★ 2 - Poor</option>
        <option value="1">★ 1 - Bad</option>
      </select>
      {problem && <p className="co-field-error">{problem}</p>}
      <div><button type="submit" className="co-button">Send feedback</button></div>
    </form>
  )
}

function RiderRating({ riderName, onSend }) {
  const [rating, setRating] = useState('')
  const [problem, setProblem] = useState('')

  function handleSubmit(event) {
    event.preventDefault()
    if (rating === '') {
      setProblem('Choose a rating from 1 to 5 stars.')
      return
    }
    setProblem('')
    onSend(Number(rating))
  }

  return (
    <form className="co-inline" onSubmit={handleSubmit}>
      <span>Rate your rider{riderName ? ` ${riderName}` : ''}:</span>
      <select value={rating} onChange={e => setRating(e.target.value)}>
        <option value="">Stars...</option>
        {[5, 4, 3, 2, 1].map(stars => <option key={stars} value={stars}>{'★'.repeat(stars)} {stars}</option>)}
      </select>
      <button type="submit" className="co-button">Rate rider</button>
      {problem && <span className="co-field-error">{problem}</span>}
    </form>
  )
}

export default function OrderDetails({ customerId, orderId, showNotice, onError, onBack }) {
  const [data, setData] = useState(null)
  const [addresses, setAddresses] = useState([])
  const [reorderAddress, setReorderAddress] = useState('')

  const loadOrder = useCallback(() => {
    api(`/api/customers/${customerId}/orders/${orderId}`).then(setData).catch(onError)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [customerId, orderId])

  useEffect(() => {
    loadOrder()
    // the customer's addresses come from Member 4's endpoint
    api(`/api/customers/${customerId}/addresses`)
      .then(list => setAddresses(Array.isArray(list) ? list : []))
      .catch(() => setAddresses([]))
  }, [customerId, loadOrder])

  async function handleCancel() {
    const { order } = data
    const refundText = order.payment_method === 'Cash'
      ? 'You chose cash on delivery, so you will not be charged anything.'
      : `${money(order.refundable_amount)} will be refunded to your wallet.`

    const sure = window.confirm(
      `Cancel order #${order.order_id}?\n\n`
      + `All parts of this order will be cancelled and nothing will be delivered. ${refundText}\n\n`
      + 'This cannot be undone.',
    )
    if (!sure) return

    try {
      const reply = await post(`/api/customers/${customerId}/orders/${orderId}/cancel`)
      showNotice(reply.message)
    } catch (error) {
      onError(error)
    }
    loadOrder()
  }

    async function handleReorder(event) {
        event.preventDefault()
        if (reorderAddress === '') {
            onError(new Error('Choose the address you want this order delivered to.'))
            return
        }

        const address = addresses.find(a => String(a.addressId) === reorderAddress)
        const sure = window.confirm(
            `Order #${data.order.order_id} again to "${address ? address.description : 'this address'}"?\n\n`
            + 'The products you can still order will be copied into a new cart, '
            + 'and this address will become your active address.',
        )
        if (!sure) return

        try {
            const reply = await post(`/api/customers/${customerId}/orders/${orderId}/reorder`, { addressId: Number(reorderAddress) })
            showNotice(reply.message)
        } catch (error) {
            onError(error)
        }
    }

  async function sendFeedback(suborderId, feedback) {
    try {
      const reply = await post(`/api/customers/${customerId}/orders/${orderId}/suborders/${suborderId}/feedback`, feedback)
      showNotice(reply.message)
      loadOrder()
    } catch (error) {
      onError(error)
    }
  }

  async function sendRiderRating(suborderId, rating) {
    try {
      const reply = await post(`/api/customers/${customerId}/orders/${orderId}/suborders/${suborderId}/rate-rider`, { rating })
      showNotice(reply.message)
      loadOrder()
    } catch (error) {
      onError(error)
    }
  }

  if (!data) {
    return (
      <div className="profile-page">
        <button type="button" className="secondary-button co-back" onClick={onBack}>← All my orders</button>
        <p className="co-muted">Loading order...</p>
      </div>
    )
  }

  const { order, suborders } = data

  return (
    <div className="profile-page">
      <button type="button" className="secondary-button co-back" onClick={onBack}>← All my orders</button>

      <section className="profile-section">
        <div className="co-title-row">
          <h1>Order #{order.order_id}</h1>
          <StatusTag status={order.status} />
        </div>
        <div className="co-facts">
          <div><span>Placed on</span>{order.order_date}</div>
          <div><span>Zone</span>{order.zone_name}</div>
          <div><span>Discount</span>{money(order.discount_amount)}</div>
          <div><span>Total</span><strong>{money(order.total_amount)}</strong></div>
          <div><span>Paid by</span>{order.payment_method ?? '-'}</div>
          {Number(order.refunded_amount) > 0 && <div><span>Refunded</span>{money(order.refunded_amount)}</div>}
        </div>
        {order.status === 'Placed' && (
          <p style={{ marginTop: 16 }}>
            <button type="button" className="delete-button" onClick={handleCancel}>Cancel this order</button>
          </p>
        )}
      </section>

      {suborders.map(part => (
        <section className="profile-section" key={part.suborder_id}>
          <h2>{part.business_name} <span className="co-muted">· part #{part.suborder_id}</span></h2>
          <Progress status={part.status} />
          <Arrival part={part} />
          <p className="co-muted">
            Items {money(part.total_price)} + delivery {money(part.delivery_fee)}
            {part.rider_name && <> · Rider: {part.rider_name}</>}
            {part.picked_up_at && <> · Picked up at {part.picked_up_at}</>}
          </p>

          {part.status === 'Delivered' && (
            <div className="co-feedback">
              {part.has_feedback === 1
                ? <p><span className="co-tag good">You already rated this business. Thank you!</span></p>
                : <FeedbackForm onSend={feedback => sendFeedback(part.suborder_id, feedback)} />}

              {part.delivery_id != null && (part.rider_rating != null
                ? <p>You gave the rider {'★'.repeat(part.rider_rating)} ({part.rider_rating}/5).</p>
                : <RiderRating riderName={part.rider_name} onSend={rating => sendRiderRating(part.suborder_id, rating)} />)}
            </div>
          )}
        </section>
      ))}

      <section className="profile-section">
        <h2>Order this again</h2>
        <p className="form-note">
          We copy the products you can still order into a new cart. The address must be in {order.zone_name}, and it becomes your active address.
        </p>
        <form className="co-inline" onSubmit={handleReorder}>
          <select value={reorderAddress} onChange={e => setReorderAddress(e.target.value)}>
            <option value="">Choose an address...</option>
            {addresses.map(address => (
              <option key={address.addressId} value={address.addressId}>
                {address.description} ({address.zoneName}){address.zoneName !== order.zone_name ? ' - different zone' : ''}
              </option>
            ))}
          </select>
          <button type="submit" className="co-button">Reorder</button>
        </form>
      </section>
    </div>
  )
}
