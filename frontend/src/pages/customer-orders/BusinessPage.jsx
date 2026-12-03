import { useCallback, useEffect, useState } from 'react'
import { api, money, post, ratingText } from './ordersApi.js'

// 3.6 a) The business page: details, open now, rating and available products.
// 3.6 b) The ♡ buttons add / remove the business or a product from my favorites.

export default function BusinessPage({ customerId, businessId, showNotice, onError, onBack }) {
  const [page, setPage] = useState(null)
  const [quantities, setQuantities] = useState({})
  const [notes, setNotes] = useState({})

  const loadPage = useCallback(() => {
    api(`/api/customers/${customerId}/businesses/${businessId}`).then(setPage).catch(onError)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [customerId, businessId])

  useEffect(() => {
    loadPage()
  }, [loadPage])

  async function toggleFavorite(itemId, itemType) {
    try {
      const reply = await post(`/api/customers/${customerId}/favorites`, { itemId, itemType })
      showNotice(reply.message)
      loadPage()
    } catch (error) {
      onError(error)
    }
  }

  // Uses Member 4's cart endpoints (Create_Cart, Add_To_Cart).
  async function addToCart(productId) {
    const quantity = Number(quantities[productId] ?? 1)
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > 10) {
      onError(new Error('The quantity must be a whole number from 1 to 10.'))
      return
    }
    try {
      let cart = await api(`/api/customers/${customerId}/cart`)
      if (!cart?.success) {
        await post(`/api/customers/${customerId}/cart`)
        cart = await api(`/api/customers/${customerId}/cart`)
      }
      const note = (notes[productId] ?? '').trim()
      const reply = await post(`/api/customers/cart/${cart.cartId}/items`, {
        productId,
        quantity,
        notes: note === '' ? null : note,
      })
      showNotice(reply.message)
    } catch (error) {
      onError(error)
    }
  }

  if (!page) {
    return (
      <div className="profile-page">
        <button type="button" className="secondary-button co-back" onClick={onBack}>← Back</button>
        <p className="co-muted">Loading business...</p>
      </div>
    )
  }

  const { details, products, isFavorite, favoriteProductIds } = page

  return (
    <div className="profile-page">
      <button type="button" className="secondary-button co-back" onClick={onBack}>← Back</button>

      <section className="profile-section">
        <div className="co-title-row">
          <div>
            <h1>{details.business_name}</h1>
            {details.description && <p className="co-muted">{details.description}</p>}
          </div>
          <button type="button" className="secondary-button" onClick={() => toggleFavorite(details.business_id, 'Business')}>
            {isFavorite ? '♥ In my favorites' : '♡ Add to favorites'}
          </button>
        </div>

        <div className="co-facts">
          <div>
            <span>Now</span>
            {details.is_open_now ? <span className="co-tag good">Open now</span> : <span className="co-tag warn">Closed now</span>}
          </div>
          <div>
            <span>Hours</span>
            {details.opening_hour === details.closing_hour ? 'Open 24 hours' : `${details.opening_hour} – ${details.closing_hour}`}
          </div>
          <div><span>Zone</span>{details.zone_name}</div>
          <div><span>Usual delivery time</span>about {details.expected_delivery_time} min</div>
          <div><span>Rating</span>{ratingText(details.avg_rating, details.ratings_count)}</div>
          {details.link_website && (
            <div><span>Website</span><a href={details.link_website} target="_blank" rel="noreferrer">{details.link_website}</a></div>
          )}
        </div>

        {details.status !== 'Active' && <p className="error-text">This business is not taking orders right now.</p>}
      </section>

      <section className="profile-section">
        <h2>Products</h2>
        {products.length === 0 ? (
          <p className="form-note">This business has no products you can order right now.</p>
        ) : (
          <table className="co-table">
            <thead>
              <tr><th>Product</th><th>Category</th><th>Price</th><th>Qty</th><th>Note (optional)</th><th></th></tr>
            </thead>
            <tbody>
              {products.map(product => {
                const liked = favoriteProductIds.includes(product.product_id)
                return (
                  <tr key={product.product_id}>
                    <td>
                      <strong>{product.product_name}</strong>
                      {product.description && <div className="co-muted">{product.description}</div>}
                    </td>
                    <td>{product.category}</td>
                    <td>
                      {Number(product.discount_amount) > 0
                        ? <><s className="co-muted">{money(product.price)}</s> {money(product.final_price)}</>
                        : money(product.price)}
                    </td>
                    <td>
                      <input
                        type="number" min="1" max="10" style={{ width: 60 }}
                        value={quantities[product.product_id] ?? 1}
                        onChange={event => setQuantities({ ...quantities, [product.product_id]: event.target.value })}
                      />
                    </td>
                    <td>
                      <input
                        type="text" maxLength={255} placeholder="e.g. no onions"
                        value={notes[product.product_id] ?? ''}
                        onChange={event => setNotes({ ...notes, [product.product_id]: event.target.value })}
                      />
                    </td>
                    <td>
                      <div className="co-inline">
                        <button type="button" className="co-button" onClick={() => addToCart(product.product_id)}>Add to cart</button>
                        <button
                          type="button" className="secondary-button"
                          title={liked ? 'Remove from favorites' : 'Add to favorites'}
                          onClick={() => toggleFavorite(product.product_id, 'Product')}
                        >
                          {liked ? '♥' : '♡'}
                        </button>
                      </div>
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        )}
      </section>
    </div>
  )
}
