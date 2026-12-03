import { useEffect, useState } from 'react'
import { api, ratingText } from './ordersApi.js'

// 3.6 a) Search businesses by name, or browse them by product category.

const MATCH_LABELS = {
  1: 'Exact match',
  2: 'Starts with your search',
  3: 'Contains your search',
}

export default function BrowseBusinesses({ customerId, onError, onOpenBusiness }) {
  const [keyword, setKeyword] = useState('')
  const [searchedFor, setSearchedFor] = useState('')
  const [searchResults, setSearchResults] = useState(null)
  const [searchError, setSearchError] = useState('')

  const [categories, setCategories] = useState([])
  const [category, setCategory] = useState('')
  const [categoryResults, setCategoryResults] = useState(null)

  useEffect(() => {
    api(`/api/customers/${customerId}/categories`)
      .then(data => setCategories(Array.isArray(data) ? data : []))
      .catch(onError)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [customerId])

  async function handleSearch(event) {
    event.preventDefault()
    const text = keyword.trim()
    if (text === '') {
      setSearchError('Type part of a business name to search.')
      return
    }
    setSearchError('')
    try {
      const results = await api(`/api/customers/${customerId}/search?keyword=${encodeURIComponent(text)}`)
      setSearchResults(results)
      setSearchedFor(text)
    } catch (error) {
      onError(error)
    }
  }

  async function handleCategoryChange(event) {
    const chosen = event.target.value
    setCategory(chosen)
    setCategoryResults(null)
    if (chosen === '') return
    try {
      setCategoryResults(await api(`/api/customers/${customerId}/browse?category=${encodeURIComponent(chosen)}`))
    } catch (error) {
      onError(error)
    }
  }

  return (
    <div className="profile-page">
      <div className="page-heading">
        <h1>Find Businesses</h1>
        <p className="page-description">Search for a business by name, or browse by what you want to order.</p>
      </div>

      <section className="profile-section">
        <h2>Search by name</h2>
        <form className="co-inline" onSubmit={handleSearch}>
          <input
            type="text"
            maxLength={100}
            value={keyword}
            placeholder="e.g. Pizza, Grill, Pharmacy..."
            onChange={event => setKeyword(event.target.value)}
          />
          <button className="co-button" type="submit">Search</button>
        </form>
        {searchError && <p className="co-field-error">{searchError}</p>}

        {searchResults && searchResults.length === 0 && (
          <p className="form-note">
            No open businesses that deliver to your active address match “{searchedFor}”. Try a shorter word, or change your active address.
          </p>
        )}

        {searchResults && searchResults.length > 0 && (
          <table className="co-table">
            <thead>
              <tr><th>Business</th><th>Match</th><th>Rating</th></tr>
            </thead>
            <tbody>
              {searchResults.map(business => (
                <tr key={business.business_id}>
                  <td><button type="button" className="co-link" onClick={() => onOpenBusiness(business.business_id)}>{business.business_name}</button></td>
                  <td><span className="co-tag">{MATCH_LABELS[business.priority]}</span></td>
                  <td>{ratingText(business.avg_rating, business.ratings_count)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      <section className="profile-section">
        <h2>Browse by product category</h2>
        <div className="co-inline">
          <select value={category} onChange={handleCategoryChange}>
            <option value="">Choose a category...</option>
            {categories.map(name => <option key={name} value={name}>{name}</option>)}
          </select>
        </div>

        {categoryResults && categoryResults.length === 0 && (
          <p className="form-note">No business sells “{category}” right now.</p>
        )}

        {categoryResults && categoryResults.length > 0 && (
          <table className="co-table">
            <thead>
              <tr><th>Business</th><th>Zone</th><th>Delivers to you?</th><th>Usual delivery time there</th><th>Rating</th></tr>
            </thead>
            <tbody>
              {categoryResults.map(business => (
                <tr key={business.business_id}>
                  <td><button type="button" className="co-link" onClick={() => onOpenBusiness(business.business_id)}>{business.business_name}</button></td>
                  <td>{business.zone_name}</td>
                  <td>
                    {business.same_zone === 1
                      ? <span className="co-tag good">Yes</span>
                      : <span className="co-tag warn">No, other zone</span>}
                  </td>
                  <td>{business.zone_avg_delivery_time == null ? 'No deliveries yet' : `about ${Math.round(business.zone_avg_delivery_time)} min`}</td>
                  <td>{ratingText(business.avg_rating, business.ratings_count)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  )
}
