import { useCallback, useEffect, useState } from 'react'
import { api, money, post } from './ordersApi.js'

// 3.6 b) My favorite products and businesses, and the products recommended for me.

export default function MyFavorites({ customerId, showNotice, onError, onOpenBusiness }) {
  const [products, setProducts] = useState([])
  const [businesses, setBusinesses] = useState([])
  const [recommended, setRecommended] = useState([])

  const loadAll = useCallback(async () => {
    try {
      const [favProducts, favBusinesses, forYou] = await Promise.all([
        api(`/api/customers/${customerId}/favorites`),
        api(`/api/customers/${customerId}/favorite-businesses`),
        api(`/api/customers/${customerId}/recommendations`),
      ])
      setProducts(favProducts)
      setBusinesses(favBusinesses)
      setRecommended(forYou)
    } catch (error) {
      onError(error)
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [customerId])

  useEffect(() => {
    loadAll()
  }, [loadAll])

  async function toggleFavorite(itemId, itemType) {
    try {
      const reply = await post(`/api/customers/${customerId}/favorites`, { itemId, itemType })
      showNotice(reply.message)
      loadAll()
    } catch (error) {
      onError(error)
    }
  }

  const favoriteIds = products.map(product => product.product_id)

  return (
    <div className="profile-page">
      <div className="page-heading">
        <h1>Favorites</h1>
        <p className="page-description">The products and businesses you saved, and new products we think you'll like.</p>
      </div>

      <section className="profile-section">
        <h2>My favorite products</h2>
        {products.length === 0 ? (
          <p className="form-note">No favorite products yet. Tap ♡ next to a product on a business page to save it.</p>
        ) : (
          <table className="co-table">
            <thead><tr><th>Product</th><th>Business</th><th>Can I order it now?</th><th></th></tr></thead>
            <tbody>
              {products.map(product => (
                <tr key={product.product_id}>
                  <td>{product.product_name}</td>
                  <td>{product.business_name}</td>
                  <td>{product.is_orderable === 1 ? <span className="co-tag good">Yes</span> : <span className="co-tag warn">Not right now</span>}</td>
                  <td><button type="button" className="delete-button" onClick={() => toggleFavorite(product.product_id, 'Product')}>Remove</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="profile-section">
        <h2>My favorite businesses</h2>
        {businesses.length === 0 ? (
          <p className="form-note">No favorite businesses yet. Use “Add to favorites” on a business page.</p>
        ) : (
          <table className="co-table">
            <thead><tr><th>Business</th><th>Zone</th><th></th></tr></thead>
            <tbody>
              {businesses.map(business => (
                <tr key={business.business_id}>
                  <td>
                    <button type="button" className="co-link" onClick={() => onOpenBusiness(business.business_id)}>{business.business_name}</button>
                    {business.status !== 'Active' && <> <span className="co-tag warn">Not taking orders</span></>}
                  </td>
                  <td>{business.zone_name}</td>
                  <td><button type="button" className="delete-button" onClick={() => toggleFavorite(business.business_id, 'Business')}>Remove</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="profile-section">
        <h2>Recommended for you</h2>
        <p className="form-note">New products from the categories you order most, from businesses that deliver to your active address.</p>
        {recommended.length === 0 ? (
          <p className="form-note">Nothing to recommend yet. After a few orders, we'll suggest products you haven't tried.</p>
        ) : (
          <table className="co-table">
            <thead><tr><th>Product</th><th>Business</th><th>Category</th><th>Price</th><th></th></tr></thead>
            <tbody>
              {recommended.map(product => (
                <tr key={product.product_id}>
                  <td>{product.product_name}</td>
                  <td>{product.business_name}</td>
                  <td>{product.category}</td>
                  <td>{money(product.final_price)}</td>
                  <td>
                    <button type="button" className="secondary-button" onClick={() => toggleFavorite(product.product_id, 'Product')}>
                      {favoriteIds.includes(product.product_id) ? '♥ Saved' : '♡ Save'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  )
}
