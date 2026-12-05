import { useEffect, useMemo, useState } from 'react'
import LoginPage from './pages/Login.jsx'
import RegisterPage from './pages/Register.jsx'
import CustomerOrdersArea from './pages/customer-orders/CustomerOrdersArea.jsx'
import './App.css'
import PartnerRiderArea, { RoleStart } from './pages/partner-rider/PartnerRiderArea.jsx'

async function apiRequest(url, options = {}) {
  const response = await fetch(url, {
    credentials: 'include',
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  })

  const text = await response.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    data = text
  }

  if (!response.ok) {
    const error = new Error(data?.message || data?.error || `Request failed (HTTP ${response.status}).`)
    error.status = response.status
    throw error
  }
  return data
}

function money(value) {
  return new Intl.NumberFormat('en-EG', { style: 'currency', currency: 'EGP' }).format(Number(value || 0))
}

function CustomerApp({ onExit }) {
  const [activePage, setActivePage] = useState('Home')
  const [route, setRoute] = useState(() => window.location.pathname)
  const [customerId, setCustomerId] = useState(() => Number(localStorage.getItem('customerId') || 0))
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const [profile, setProfile] = useState(null)
  const [account, setAccount] = useState(null)
  const [catalogProducts, setCatalogProducts] = useState([])
  const [zones, setZones] = useState([])
  const [addresses, setAddresses] = useState([])
  const [cards, setCards] = useState([])
  const [vouchers, setVouchers] = useState([])
  const [cartId, setCartId] = useState(null)
  const [cartItems, setCartItems] = useState([])

  const [addressForm, setAddressForm] = useState({ description: '', zoneId: '' })
  const [profileForm, setProfileForm] = useState({ firstName: '', middleName: '', lastName: '', email: '', phone: '', dob: '' })
  const [passwordForm, setPasswordForm] = useState({ oldPassword: '', newPassword: '', newPasswordRepeat: '' })
  const [editingAddressId, setEditingAddressId] = useState(null)
  const [cardForm, setCardForm] = useState({ cardNo: '', cardHolderName: '', expirationDate: '' })
  const [showAddCard, setShowAddCard] = useState(false)
  const [productForm, setProductForm] = useState({ productId: '', quantity: 1, notes: '' })
  const [paymentMethod, setPaymentMethod] = useState('Wallet')
  const [selectedCardId, setSelectedCardId] = useState('')
  const [selectedVoucherId, setSelectedVoucherId] = useState('')
  const [quoteResult, setQuoteResult] = useState(null)
  const [quoteVersion, setQuoteVersion] = useState(0)

  const subtotal = useMemo(
    () => cartItems.reduce((sum, item) => sum + Number(item.lineTotal || 0), 0),
    [cartItems],
  )
  const itemCount = useMemo(
    () => cartItems.reduce((sum, item) => sum + Number(item.quantity || 0), 0),
    [cartItems],
  )
  const activeAddress = addresses.find((address) => address.isActive)
  const quoteUrl = activePage === 'Checkout' && cartId && itemCount > 0
    ? `/api/customers/cart/${cartId}/checkout/quote${selectedVoucherId ? '?voucherId=' + selectedVoucherId : ''}`
    : null
  const currentQuote = quoteResult?.url === quoteUrl && quoteResult.version === quoteVersion
    && quoteResult.items === cartItems ? quoteResult : null
  const quote = currentQuote?.data

  useEffect(() => {
    if (!quoteUrl) return
    const controller = new AbortController()
    const request = { url: quoteUrl, version: quoteVersion, items: cartItems }
    apiRequest(quoteUrl, { signal: controller.signal, cache: 'no-store' })
      .then(data => { if (!controller.signal.aborted) setQuoteResult({ ...request, data }) })
      .catch(error => { if (!controller.signal.aborted) setQuoteResult({ ...request, error: error.message }) })
    return () => controller.abort()
  }, [quoteUrl, quoteVersion, cartItems])

  function clearMessages() {
    setNotice('')
    setError('')
  }

  function showNotice(message) {
    setError('')
    setNotice(message)
  }

  function showError(message) {
    setNotice('')
    setError(message)
  }

  async function runAction(action, successMessage) {
    clearMessages()
    setLoading(true)
    try {
      await action()
      if (successMessage) showNotice(successMessage)
    } catch (err) {
      if (err.status === 401) {
        localStorage.removeItem('customerId')
        setCustomerId(0)
        navigate('/login')
      } else {
        showError(err.message || 'Something went wrong. Please try again.')
      }
    } finally {
      setLoading(false)
    }
  }

  async function loadProfile() {
    const data = await apiRequest(`/api/customers/${customerId}/profile`)
    setProfile(data)
  }

  async function loadAccount() {
    const data = await apiRequest(`/api/customers/${customerId}/account`)
    setAccount(data)
    setProfileForm({
      firstName: data.firstName || '', middleName: data.middleName || '',
      lastName: data.lastName || '', email: data.email || '',
      phone: (data.phone || '').trim(), dob: data.dob || '',
    })
  }

  async function loadZones() {
    const data = await apiRequest('/api/customers/catalog/zones')
    setZones(Array.isArray(data) ? data : [])
  }

  async function loadCatalog() {
    const data = await apiRequest('/api/customers/catalog/products')
    setCatalogProducts(Array.isArray(data) ? data : [])
  }


  async function loadAddresses() {
    const data = await apiRequest(`/api/customers/${customerId}/addresses`)
    setAddresses(Array.isArray(data) ? data : [])
  }

  async function loadCards() {
    const data = await apiRequest(`/api/customers/${customerId}/cards`)
    setCards(Array.isArray(data) ? data : [])
  }

  async function loadVouchers() {
    const data = await apiRequest(`/api/customers/${customerId}/vouchers`)
    setVouchers(Array.isArray(data) ? data : [])
  }

  async function loadCart() {
    const cartResponse = await apiRequest(`/api/customers/${customerId}/cart`)
    if (!cartResponse?.success || !cartResponse.cartId) {
      setCartId(null)
      setCartItems([])
      return
    }
    setCartId(cartResponse.cartId)
    const items = await apiRequest(`/api/customers/cart/${cartResponse.cartId}/items`)
    setCartItems(Array.isArray(items) ? items : [])
  }

  async function loadPageData(page) {
    clearMessages()
    setLoading(true)
    try {
      if (page === 'Home') {
        await Promise.all([loadProfile(), loadAddresses(), loadCart(), loadCatalog()])
      } else if (page === 'My Profile') {
        await Promise.all([loadProfile(), loadAccount(), loadAddresses()])
      } else if (page === 'My Addresses') {
        await Promise.all([loadAddresses(), loadZones()])
      } else if (page === 'Payment Cards') {
        await loadCards()
      } else if (page === 'Shopping Cart') {
        await Promise.all([loadAddresses(), loadCart(), loadCatalog()])
      } else if (page === 'My Vouchers') {
        await loadVouchers()
      } else if (page === 'Checkout') {
        await Promise.all([loadProfile(), loadAddresses(), loadCards(), loadVouchers(), loadCart()])
      }
    } catch (err) {
      if (err.status === 401) {
        localStorage.removeItem('customerId')
        setCustomerId(0)
        navigate('/login')
      } else {
        showError(err.message || 'Could not load data from the backend.')
      }
    } finally {
      setLoading(false)
    }
  }

  function navigate(path) {
    if (window.location.pathname !== path) window.history.pushState({}, '', path)
    setRoute(path)
  }

  useEffect(() => {
    function handlePopState() {
      setRoute(window.location.pathname)
    }
    window.addEventListener('popstate', handlePopState)
    return () => window.removeEventListener('popstate', handlePopState)
  }, [])

  useEffect(() => {
    if (customerId > 0) loadPageData(activePage)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [activePage, customerId])

  useEffect(() => {
    if (customerId > 0 && (route === '/login' || route === '/register')) navigate('/')
    if (customerId === 0 && route !== '/login' && route !== '/register') navigate('/login')
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [customerId, route])

  async function saveProfile(event) {
    event.preventDefault()
    await runAction(async () => {
      await apiRequest(`/api/customers/${customerId}/profile`, {
        method: 'PUT', body: JSON.stringify({
          ...profileForm, middleName: profileForm.middleName.trim() || null,
          dob: profileForm.dob || null,
        }),
      })
      await Promise.all([loadAccount(), loadProfile()])
    }, 'Profile updated successfully.')
  }

  async function changePassword(event) {
    event.preventDefault()
    if (passwordForm.newPassword.length > 30) {
      showError('The new password cannot exceed 30 characters.')
      return
    }
    if (passwordForm.newPassword !== passwordForm.newPasswordRepeat) {
      showError('The new password and confirmation do not match.')
      return
    }
    await runAction(async () => {
      await apiRequest(`/api/customers/${customerId}/password`, {
        method: 'PUT', body: JSON.stringify(passwordForm),
      })
      setPasswordForm({ oldPassword: '', newPassword: '', newPasswordRepeat: '' })
    }, 'Password changed successfully.')
  }

  async function saveAddress(event) {
    event.preventDefault()
    const payload = {
      description: addressForm.description.trim(),
      zoneId: Number(addressForm.zoneId),
      action: editingAddressId ? 'Update' : 'Add',
    }

    await runAction(async () => {
      if (editingAddressId) {
        await apiRequest(`/api/customers/${customerId}/addresses/${editingAddressId}`, {
          method: 'PUT', body: JSON.stringify(payload),
        })
      } else {
        await apiRequest(`/api/customers/${customerId}/addresses`, {
          method: 'POST', body: JSON.stringify({ description: payload.description, zoneId: payload.zoneId }),
        })
      }
      setAddressForm({ description: '', zoneId: '' })
      setEditingAddressId(null)
      await Promise.all([loadAddresses(), loadProfile()])
    }, editingAddressId ? 'Address updated successfully.' : 'Address added successfully.')
  }

  function startEditAddress(address) {
    setEditingAddressId(address.addressId)
    setAddressForm({ description: address.description || '', zoneId: String(address.zoneId || '') })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  async function setActiveAddress(addressId) {
    await runAction(async () => {
      await apiRequest(`/api/customers/${customerId}/addresses/${addressId}/active`, { method: 'PUT' })
      await Promise.all([loadAddresses(), loadProfile()])
    }, 'Active delivery address changed successfully.')
  }

  async function deleteAddress(addressId) {
    if (!window.confirm('Are you sure you want to delete this address?')) return
    await runAction(async () => {
      await apiRequest(`/api/customers/${customerId}/addresses/${addressId}`, {
        method: 'PUT', body: JSON.stringify({ description: null, zoneId: null, action: 'Delete' }),
      })
      await Promise.all([loadAddresses(), loadProfile()])
    }, 'Address deleted successfully.')
  }

  async function addCard(event) {
    event.preventDefault()
    const cardNo = cardForm.cardNo.replace(/\s/g, '')
    if (!/^\d{16}$/.test(cardNo)) {
      showError('Enter a valid 16-digit card number.')
      return
    }
    await runAction(async () => {
      const [year, month] = cardForm.expirationDate.split('-').map(Number)
      const lastDay = new Date(year, month, 0).getDate()
      const expirationDate = `${cardForm.expirationDate}-${String(lastDay).padStart(2, '0')}`
      await apiRequest(`/api/customers/${customerId}/cards`, {
        method: 'POST',
        body: JSON.stringify({
          cardNo,
          cardHolderName: cardForm.cardHolderName.trim(),
          expirationDate,
        }),
      })
      setCardForm({ cardNo: '', cardHolderName: '', expirationDate: '' })
      await loadCards()
    }, 'Payment card added successfully.')
  }

  async function logout() {
    try {
      await apiRequest('/api/customers/logout', { method: 'POST' })
    } catch (err) {
      // Clear the local customer state even if the server session has already expired.
    }
    localStorage.removeItem('customerId')
    setCustomerId(0)
    setProfile(null)
    setAccount(null)
    setAddresses([])
    setCards([])
    setVouchers([])
    setCartId(null)
    setCartItems([])
    setActivePage('Home')
    onExit()
  }

  async function deleteCard(cardId) {
    if (!window.confirm('Delete this saved card?')) return
    await runAction(async () => {
      await apiRequest(`/api/customers/${customerId}/cards/${cardId}`, { method: 'DELETE' })
      await loadCards()
    }, 'Card deleted successfully.')
  }

  async function updateQuantity(productId, quantity) {
    if (!cartId) return
    await runAction(async () => {
      await apiRequest(`/api/customers/${customerId}/cart/${cartId}/items/${productId}/quantity`, {
        method: 'PUT', body: JSON.stringify({ quantity }),
      })
      await loadCart()
    }, 'Cart quantity updated.')
  }

  async function ensureCart() {
    if (cartId) return cartId
    await apiRequest(`/api/customers/${customerId}/cart`, { method: 'POST' })
    const result = await apiRequest(`/api/customers/${customerId}/cart`)
    if (!result?.success || !result.cartId) throw new Error('The cart was created, but no active cart ID was returned.')
    setCartId(result.cartId)
    return result.cartId
  }

  async function addProductToCart(event) {
    event.preventDefault()
    const productId = Number(productForm.productId)
    const quantity = Number(productForm.quantity)
    if (!Number.isInteger(productId) || productId <= 0 || !Number.isInteger(quantity) || quantity < 1 || quantity > 10) {
      showError('Enter a valid product ID and a quantity between 1 and 10.')
      return
    }
    await runAction(async () => {
      const currentCartId = await ensureCart()
      await apiRequest(`/api/customers/cart/${currentCartId}/items`, {
        method: 'POST',
        body: JSON.stringify({ productId, quantity, notes: productForm.notes.trim() }),
      })
      setProductForm({ productId: '', quantity: 1, notes: '' })
      await loadCart()
    }, 'Product added to your database cart.')
  }

  async function removeCartItem(productId) {
    if (!window.confirm('Remove this product from your cart?')) return
    await runAction(async () => {
      await apiRequest(`/api/customers/cart/${cartId}/items/${productId}`, { method: 'DELETE' })
      await loadCart()
    }, 'Product removed from your cart.')
  }

  async function checkout(event) {
    event.preventDefault()
    if (!cartId || cartItems.length === 0) {
      showError('Your cart is empty. Add products before checkout.')
      return
    }
    if (!activeAddress) {
      showError('Please add and select an active delivery address first.')
      return
    }
    if (paymentMethod === 'Card' && !selectedCardId) {
      showError('Please select a saved payment card.')
      return
    }
    if (!quote) {
      showError('Wait for the order total before checking out.')
      return
    }
    await runAction(async () => {
      try {
        await apiRequest(`/api/customers/cart/${cartId}/checkout`, {
          method: 'POST',
          body: JSON.stringify({
            voucherId: selectedVoucherId ? Number(selectedVoucherId) : null,
            paymentMethod,
            cardId: paymentMethod === 'Card' ? Number(selectedCardId) : null,
            expectedTotal: quote.total,
          }),
        })
      } catch (error) {
        if (error.status === 409) setQuoteVersion(version => version + 1)
        throw error
      }
      setSelectedVoucherId('')
      setSelectedCardId('')
      await Promise.all([loadCart(), loadProfile(), loadVouchers()])
    }, 'Checkout completed successfully. Your order was submitted to the database.')
  }

  const navItems = [
    ['⌂', 'Home'], ['♙', 'My Profile'], ['♧', 'My Addresses'],
    ['▤', 'Payment Cards'], ['🛒', 'Shopping Cart'], ['◇', 'My Vouchers'], ['→', 'Checkout'],
    // Member 5 pages (section 3.6)
    ['⌕', 'Find Businesses'], ['♡', 'Favorites'], ['▦', 'My Orders'],
  ]

  function heading(title, description) {
    return <div className="page-heading"><h1>{title}</h1><p className="page-description">{description}</p></div>
  }

  function renderHome() {
    return <>
      <section className="welcome">
        <h1>Welcome back{profile?.customerName ? `, ${profile.customerName}` : ''}!</h1>
        <p>Your neighborhood delivery account.</p>
      </section>
      <section className="hero">
        <div><small>YOUR EVERYDAY, SIMPLIFIED</small><h2>Local favorites.<br />One easy delivery.</h2><p>Manage your account, delivery address and orders.</p></div>
        <div className="checkout-card"><strong>🛒 {itemCount} items in your cart</strong><p>{money(subtotal)} subtotal</p><button onClick={() => setActivePage('Shopping Cart')}>View Cart</button></div>
      </section>
      <section className="info-grid">
        <div className="info-card"><span>♙ &nbsp; Customer</span><h3>{profile?.customerName || 'Loading profile...'}</h3><small>Customer ID: {customerId}</small></div>
        <div className="info-card"><span>▣ &nbsp; Wallet balance</span><h2>{profile ? money(profile.walletBalance) : '—'}</h2><small>From your customer account</small></div>
        <div className="info-card"><span>⌖ &nbsp; Active address</span><h3>{profile?.activeAddress || 'No active address'}</h3><small>{profile?.activeZone || 'Choose a delivery address'}</small></div>
      </section>
      <section className="account-section"><h2>Manage your account</h2><div className="account-grid">
        {navItems.slice(1).map(([icon, title]) => <button className="account-card" key={title} onClick={() => setActivePage(title)}><span className="account-icon">{icon}</span><div><strong>{title}</strong><p>Open {title.toLowerCase()}</p></div></button>)}
      </div></section>
      <section className="profile-section"><h2>Available products</h2>{catalogProducts.length === 0 ? <p>No available products were returned by the database.</p> : <div className="catalog-grid">{catalogProducts.filter(product => !activeAddress || Number(product.zoneId) === Number(activeAddress.zoneId)).map(product => <article className="catalog-card" key={product.productId}><small>{product.businessName} · {product.zoneName}</small><h3>{product.productName}</h3><p>{product.description || product.category}</p><strong>{money(product.finalPrice)}</strong><button type="button" onClick={() => { setProductForm({ productId: String(product.productId), quantity: 1, notes: '' }); setActivePage('Shopping Cart') }}>Add to cart</button></article>)}</div>}</section>
    </>
  }

  function renderProfile() {
    return <div className="profile-page">{heading('My Profile', 'Your customer information retrieved from SQL Server.')}
      {!profile ? <p>Profile information is not available.</p> : <>
        <div className="profile-summary"><div><h2>{profile.customerName}</h2><p>Customer ID · {profile.customerId}</p><span className="status">{profile.accountStatus}</span></div><div className="wallet"><span>Wallet balance</span><h2>{money(profile.walletBalance)}</h2><small>Current database balance</small></div></div>
        <section className="profile-section"><h2>Edit personal information</h2><form onSubmit={saveProfile}><div className="profile-form">
          <label>First name<input value={profileForm.firstName} onChange={e => setProfileForm({ ...profileForm, firstName: e.target.value })} required /></label>
          <label>Middle name<input value={profileForm.middleName} onChange={e => setProfileForm({ ...profileForm, middleName: e.target.value })} /></label>
          <label>Last name<input value={profileForm.lastName} onChange={e => setProfileForm({ ...profileForm, lastName: e.target.value })} required /></label>
          <label>Username<input value={account?.username || ''} readOnly /></label>
          <label>Email<input type="email" value={profileForm.email} onChange={e => setProfileForm({ ...profileForm, email: e.target.value })} required /></label>
          <label>Phone (11 digits)<input value={profileForm.phone} maxLength="11" onChange={e => setProfileForm({ ...profileForm, phone: e.target.value.replace(/\D/g, '') })} required /></label>
          <label>Date of birth<input type="date" value={profileForm.dob || ''} onChange={e => setProfileForm({ ...profileForm, dob: e.target.value })} /></label>
        </div><div className="profile-buttons"><button type="submit" disabled={loading}>Save Changes</button></div></form></section>
        <section className="profile-section"><h2>Active delivery address</h2><div className="address-summary"><div><strong>{profile.activeAddress || 'No active address'}</strong><p>{profile.activeZone || 'No active zone'}</p></div><button className="secondary-button" onClick={() => setActivePage('My Addresses')}>Manage Addresses</button></div></section>
        <section className="profile-section"><h2>Change password</h2><form onSubmit={changePassword}><div className="profile-form">
          <label>Current password<input type="password" autoComplete="current-password" value={passwordForm.oldPassword} onChange={e => setPasswordForm({ ...passwordForm, oldPassword: e.target.value })} required /></label>
          <label>New password<input type="password" autoComplete="new-password" maxLength="30" value={passwordForm.newPassword} onChange={e => setPasswordForm({ ...passwordForm, newPassword: e.target.value })} required /></label>
          <label>Confirm new password<input type="password" autoComplete="new-password" maxLength="30" value={passwordForm.newPasswordRepeat} onChange={e => setPasswordForm({ ...passwordForm, newPasswordRepeat: e.target.value })} required /></label>
        </div><div className="profile-buttons"><button type="submit" disabled={loading}>Change Password</button></div><p className="form-note">This uses the existing Change_Password stored procedure.</p></form></section>
      </>}
    </div>
  }

  function renderAddresses() {
    return <div className="profile-page">{heading('My Addresses', 'Add, update, delete and choose your active delivery address.')}
      <section className="profile-section"><h2>{editingAddressId ? 'Update address' : 'Add a new address'}</h2><form onSubmit={saveAddress}><div className="profile-form"><label>Address description<input value={addressForm.description} onChange={(e) => setAddressForm({ ...addressForm, description: e.target.value })} placeholder="Building, street, apartment..." required /></label><label>Delivery zone<select value={addressForm.zoneId} onChange={(e) => setAddressForm({ ...addressForm, zoneId: e.target.value })} required><option value="">Select a zone</option>{zones.map(zone => <option key={zone.zoneId} value={zone.zoneId}>{zone.zoneName} · {money(zone.deliveryFee)} delivery</option>)}</select></label></div><div className="profile-buttons"><button type="submit" disabled={loading}>{editingAddressId ? 'Save Address' : 'Add Address'}</button>{editingAddressId && <button type="button" className="secondary-button" onClick={() => { setEditingAddressId(null); setAddressForm({ description: '', zoneId: '' }) }}>Cancel</button>}</div></form><p className="form-note">Delivery zones are loaded from the database.</p></section>
      <section className="profile-section"><h2>Saved addresses ({addresses.length})</h2>{addresses.length === 0 ? <p>No saved addresses were returned for this customer.</p> : <div className="addresses-list">{addresses.map((address) => <div className="saved-address" key={address.addressId}><div><h3>Address #{address.addressId} {address.isActive && <span className="status">Active</span>}</h3><p>{address.description}</p><small>{address.zoneName} · Zone {address.zoneId}</small></div><div className="address-actions">{!address.isActive && <button className="secondary-button" onClick={() => setActiveAddress(address.addressId)} disabled={loading}>Set as Active</button>}<button className="secondary-button" onClick={() => startEditAddress(address)}>Edit</button><button className="delete-button" onClick={() => deleteAddress(address.addressId)} disabled={loading}>Delete</button></div></div>)}</div>}</section>
    </div>
  }

  function renderCards() {
    const formatExpiry = (value) => {
      if (!value) return '—'
      const date = new Date(value)
      if (Number.isNaN(date.getTime())) return String(value)
      return `${String(date.getMonth() + 1).padStart(2, '0')}/${String(date.getFullYear()).slice(-2)}`
    }
    return <div className="profile-page cards-page">
      {heading('Payment Cards', 'Your saved cards, ready for a faster checkout.')}
      <div className="cards-toolbar"><span>{cards.length} saved payment card{cards.length === 1 ? '' : 's'}</span><button className="add-card-button" onClick={() => setShowAddCard(value => !value)}>{showAddCard ? 'Close' : '+ Add New Card'}</button></div>
      {showAddCard && <section className="profile-section add-card-panel"><div className="add-card-heading"><div><h2>Add a new payment card</h2><p>Enter your card details to save it to your account.</p></div></div><form onSubmit={addCard}><div className="profile-form"><label>Card number<input inputMode="numeric" maxLength="16" autoComplete="cc-number" value={cardForm.cardNo} onChange={(e) => setCardForm({ ...cardForm, cardNo: e.target.value.replace(/\D/g, '').slice(0, 16) })} placeholder="0000 0000 0000 0000" required /></label><label>Cardholder name<input autoComplete="cc-name" value={cardForm.cardHolderName} onChange={(e) => setCardForm({ ...cardForm, cardHolderName: e.target.value })} placeholder="Name on card" required /></label><label>Expiration date<input type="month" autoComplete="cc-exp" value={cardForm.expirationDate} onChange={(e) => setCardForm({ ...cardForm, expirationDate: e.target.value })} required /></label></div><div className="profile-buttons"><button type="submit" disabled={loading}>{loading ? 'Saving...' : 'Save Card'}</button><button type="button" className="secondary-button" onClick={() => setShowAddCard(false)}>Cancel</button></div></form><p className="form-note">Only the last four digits are displayed after saving. Cards linked to an existing payment cannot be deleted.</p></section>}
      {cards.length === 0 ? <section className="empty-cards"><div className="empty-card-icon">▤</div><h2>No saved cards yet</h2><p>Add a payment card to make checkout faster and easier.</p><button className="add-card-button" onClick={() => setShowAddCard(true)}>Add Your First Card</button></section> : <div className="saved-cards-grid">{cards.map((card, index) => <article className="saved-card-shell" key={card.cardId}><div className={`payment-card-visual ${index % 2 === 0 ? 'visa-card' : 'mastercard-card'}`}><div className="payment-card-top"><span className="chip-icon">▤</span><strong>{index % 2 === 0 ? 'VISA' : 'Mastercard'}</strong></div><div className="payment-card-number">•••• •••• •••• {card.lastFourDigits}</div><div className="payment-card-bottom"><div><small>CARDHOLDER</small><span>{card.cardHolderName || profile?.customerName || 'Cardholder'}</span></div><div><small>EXPIRES</small><span>{formatExpiry(card.expirationDate)}</span></div></div></div><div className="saved-card-footer"><span>Ending in {card.lastFourDigits}</span><button className="delete-card-link" onClick={() => deleteCard(card.cardId)} disabled={loading}>♜ &nbsp;Delete</button></div></article>)}</div>}
      <div className="card-security-note"><span>♙</span><div><strong>Your card details are protected</strong><p>Saved cards show only the last four digits. Full card numbers are never displayed here.</p></div></div>
    </div>
  }

  function renderCart() {
    return <div className="profile-page">{heading('Shopping Cart', 'Your active cart and its items are loaded from the database.')}
      {!cartId && <section className="profile-section"><h2>No active cart</h2><p>Create a cart using your current active delivery address.</p><button onClick={() => runAction(async () => { await apiRequest(`/api/customers/${customerId}/cart`, { method: 'POST' }); await loadCart() }, 'Cart created successfully.')} disabled={loading}>Create Cart</button></section>}
      <section className="profile-section"><h2>Add an existing product</h2><form onSubmit={addProductToCart}><div className="profile-form"><label>Product<select value={productForm.productId} onChange={(e) => setProductForm({ ...productForm, productId: e.target.value })} required><option value="">Select a product</option>{catalogProducts.filter(product => !activeAddress || Number(product.zoneId) === Number(activeAddress.zoneId)).map(product => <option key={product.productId} value={product.productId}>{product.productName} — {product.businessName} ({money(product.finalPrice)})</option>)}</select></label><label>Quantity (1–10)<input type="number" min="1" max="10" value={productForm.quantity} onChange={(e) => setProductForm({ ...productForm, quantity: Number(e.target.value) })} required /></label><label>Notes (optional)<input value={productForm.notes} onChange={(e) => setProductForm({ ...productForm, notes: e.target.value })} placeholder="Special instructions" /></label></div><div className="profile-buttons"><button type="submit" disabled={loading}>Add to Cart</button></div></form><p className="form-note">Only available products from active businesses are shown. The database checks delivery-zone compatibility when adding them.</p></section>
      <section className="profile-section"><h2>Your items ({itemCount})</h2>{cartItems.length === 0 ? <p>Your active cart is empty.</p> : <div className="addresses-list">{cartItems.map((item) => <div className="saved-address cart-row" key={item.productId}><div><h3>{item.productName}</h3><p>{item.businessName} · Product #{item.productId}</p><div className="quantity-control"><button type="button" className="secondary-button" onClick={() => updateQuantity(item.productId, item.quantity - 1)} disabled={loading || item.quantity <= 1}>−</button><span>Quantity: {item.quantity}</span><button type="button" className="secondary-button" onClick={() => updateQuantity(item.productId, item.quantity + 1)} disabled={loading || item.quantity >= 10}>+</button></div>{item.notes ? <p>Notes: {item.notes}</p> : null}<strong>{money(item.unitPrice)} each</strong>{item.isAvailable === false && <p className="error-text">Currently unavailable</p>}</div><strong>{money(item.lineTotal)}</strong><button className="delete-button" onClick={() => removeCartItem(item.productId)} disabled={loading}>Remove</button></div>)}</div>}<div className="totals"><h3>Subtotal <strong>{money(subtotal)}</strong></h3></div><p className="form-note">Delivery fees and final order totals are calculated by Checkout_Cart in the database.</p><button disabled={!cartItems.length} onClick={() => setActivePage('Checkout')}>Proceed to Checkout</button></section>
    </div>
  }

  function renderVouchers() {
    return <div className="profile-page">{heading('My Vouchers', 'Available vouchers returned by your database function.')}
      <section className="profile-section"><h2>Available vouchers ({vouchers.length})</h2>{vouchers.length === 0 ? <p>No unused and unexpired vouchers were returned.</p> : <div className="voucher-grid">{vouchers.map((voucher) => <div className="voucher-card" key={voucher.voucherId}><div><strong>{voucher.promoCode}</strong><p>{voucher.isPercentage ? `${voucher.amount}% discount` : `${money(voucher.amount)} discount`}</p><small>Expires {voucher.expiryDate}</small></div><span className="status">Available</span></div>)}</div>}</section>
    </div>
  }

  function renderCheckout() {
    const productIcon = (name = '') => /burger|sandwich|pizza|meal|food/i.test(name) ? '🍔' : /drink|juice|coffee|water/i.test(name) ? '🥤' : /cake|dessert|sweet/i.test(name) ? '🍰' : '🛍️'
    return <div className="profile-page checkout-page">
      {heading('Checkout', 'One last look before we bring your order to your door.')}
      <form className="checkout-layout" onSubmit={checkout}>
        <div className="checkout-main-column">
          <section className="profile-section checkout-panel address-panel">
            <div className="checkout-section-heading"><span className="checkout-step">1</span><div><h2>Delivery address</h2><p>Choose where you want this order delivered.</p></div></div>
            <div className="checkout-address-grid">
              {addresses.map(address => <div key={address.addressId} className={`checkout-address-card ${address.isActive ? 'selected' : ''}`}>
                <div className="checkout-card-top"><strong>⌂ &nbsp;{address.isActive ? 'Home' : `Address ${address.addressId}`}</strong>{address.isActive && <span>ACTIVE</span>}</div>
                <p>{address.description}</p><small>{address.zoneName}</small>
              </div>)}
              {!addresses.length && <p className="form-note">No saved delivery address. Add one before checkout.</p>}
            </div>
            <button type="button" className="text-button checkout-manage" onClick={() => setActivePage('My Addresses')}>Manage addresses</button>
          </section>

          <section className="profile-section checkout-panel payment-panel">
            <div className="checkout-section-heading"><span className="checkout-step">2</span><div><h2>Payment method</h2><p>Choose how you want to pay.</p></div></div>
            <div className="checkout-payment-tabs">
              {[['Cash','Cash'],['Card','Card'],['Wallet','Wallet']].map(([value,label]) => <label key={value} className={paymentMethod === value ? 'chosen' : ''}><input type="radio" name="paymentMethod" value={value} checked={paymentMethod === value} onChange={e => setPaymentMethod(e.target.value)} />{label}</label>)}
            </div>
            {paymentMethod === 'Card' ? <div className="checkout-card-grid">{cards.map(card => <label key={card.cardId} className={`checkout-bank-card ${String(selectedCardId) === String(card.cardId) ? 'chosen' : ''}`}><input type="radio" name="savedCard" value={card.cardId} checked={String(selectedCardId) === String(card.cardId)} onChange={() => setSelectedCardId(String(card.cardId))}/><span className="card-chip">▦</span><strong>{card.cardHolderName || 'Saved card'}</strong><b>•••• •••• •••• {card.lastFourDigits}</b><small>Expires {card.expirationDate}</small></label>)}{!cards.length && <p className="form-note">You have no saved cards. Add one in Payment Cards.</p>}</div> : paymentMethod === 'Wallet' ? <div className="checkout-wallet"><span>◉</span><div><strong>Wallet balance</strong><small>Available balance</small></div><b>{money(profile?.walletBalance)}</b></div> : <div className="checkout-cash"><span>▣</span><div><strong>Cash on delivery</strong><small>Pay when your order arrives.</small></div></div>}
            <button type="button" className="text-button checkout-manage" onClick={() => setActivePage('Payment Cards')}>Manage payment cards</button>
          </section>

          <section className="profile-section checkout-panel voucher-panel">
            <div className="checkout-section-heading"><span className="checkout-step">3</span><div><h2>Apply a voucher</h2><p>Select an available voucher for this order.</p></div></div>
            <div className="checkout-voucher-grid">{vouchers.map(voucher => <button type="button" key={voucher.voucherId} className={`checkout-voucher ${String(selectedVoucherId) === String(voucher.voucherId) ? 'chosen' : ''}`} aria-pressed={String(selectedVoucherId) === String(voucher.voucherId)} onClick={() => setSelectedVoucherId(String(voucher.voucherId))}><span className="voucher-check">{String(selectedVoucherId) === String(voucher.voucherId) ? '✓' : '◇'}</span><strong>{voucher.promoCode}</strong><small>{voucher.isPercentage ? `${voucher.amount}% discount` : `${money(voucher.amount)} discount`}</small><small>Expires {voucher.expiryDate}</small></button>)}</div>
            {selectedVoucherId && <button type="button" className="secondary-button" onClick={() => setSelectedVoucherId('')}>Remove voucher</button>}
          </section>
        </div>

        <aside className="checkout-side-column">
          <section className="checkout-summary-card">
            <h2>Order summary</h2>
            {quote && <>
              {quote.businesses.map(business => <div key={business.businessId}>
                <strong>{business.businessName}</strong>
                <div className="checkout-summary-line"><span>Items</span><strong>{money(business.subtotal)}</strong></div>
                <div className="checkout-summary-line"><span>Delivery fee</span><strong>{money(business.deliveryFee)}</strong></div>
              </div>)}
              <div className="checkout-summary-line"><span>Products subtotal</span><strong>{money(quote.subtotal)}</strong></div>
              <div className="checkout-summary-line"><span>Delivery fees</span><strong>{money(quote.deliveryFees)}</strong></div>
              <div className="checkout-summary-line discount"><span>Voucher discount</span><strong>−{money(quote.voucherDiscount)}</strong></div>
              <div className="checkout-summary-total"><span>Total to pay</span><strong>{money(quote.total)}</strong></div>
            </>}
            {currentQuote?.error && <div role="alert">
              <p>{currentQuote.error}</p>
              <button type="button" className="secondary-button" onClick={() => setQuoteVersion(version => version + 1)}>Refresh total</button>
            </div>}
            {quoteUrl && !currentQuote && <p role="status">Getting the order total…</p>}
            <button className="checkout-place-order" type="submit" disabled={loading || !quote || !activeAddress || (paymentMethod === 'Card' && !selectedCardId)}>
              {loading ? 'Please wait…' : 'Place Order'}
            </button>
          </section>
          <section className="checkout-summary-card checkout-items-card"><h2>Items in your order</h2>{cartItems.map(item => <div className="checkout-item" key={item.productId}><div className="checkout-item-image">{productIcon(item.productName)}</div><div className="checkout-item-info"><strong>{item.productName}</strong><small>{item.quantity} × {money(item.unitPrice)}</small></div><b>{money(item.lineTotal)}</b></div>)}{!cartItems.length && <p className="form-note">Your cart is empty.</p>}</section>
          <p className="checkout-final-note">You will receive an order confirmation after checkout.</p>
        </aside>
      </form>
    </div>
  }

  function renderPage() {
    switch (activePage) {
      case 'Home': return renderHome()
      case 'My Profile': return renderProfile()
      case 'My Addresses': return renderAddresses()
      case 'Payment Cards': return renderCards()
      case 'Shopping Cart': return renderCart()
      case 'My Vouchers': return renderVouchers()
      case 'Checkout': return renderCheckout()
      case 'Find Businesses':
      case 'Favorites':
      case 'My Orders':
        return <CustomerOrdersArea
          key={activePage}
          page={activePage}
          customerId={customerId}
          showNotice={showNotice}
          showError={showError}
          goToPage={setActivePage}
          onSessionExpired={() => { localStorage.removeItem('customerId'); setCustomerId(0); navigate('/login') }}
        />
      default: return renderHome()
    }
  }

  if (customerId <= 0) {
    if (route === '/register') return <><RegisterPage onGoToLogin={() => navigate('/login')} /><button className="pr-exit" onClick={onExit}>Back to account selection</button></>
    return <><LoginPage onLogin={(id) => {
      localStorage.setItem('customerId', String(id))
      setCustomerId(id)
      setActivePage('Home')
      navigate('/')
    }} onRegister={() => navigate('/register')} /><button className="pr-exit" onClick={onExit}>Back to account selection</button></>
  }

  return <div className="app">
    <aside className="sidebar">
      <div className="logo"><h2>LocalLoop</h2><span>YOUR NEIGHBORHOOD, DELIVERED</span></div>
      <nav>{navItems.map(([icon, title]) => <button type="button" key={title} className={activePage === title ? 'active' : ''} onClick={() => setActivePage(title)}><span className="nav-icon">{icon}</span><span>{title}</span></button>)}</nav>
      <div className="help"><strong>Customer account</strong><p>Current customer ID: {customerId}</p>{customerId > 0 && <button type="button" className="secondary-button" onClick={logout}>Logout</button>}<p>Data comes from your backend.</p></div>
    </aside>
    <div className="main">
      <header className="header"><span>Customer account</span><div><span className="status">{profile?.accountStatus || 'Connecting'}</span><strong>{profile?.customerName || `Customer #${customerId}`}</strong></div></header>
      <main className="content">
        {notice && <div className="notice"><span>{notice}</span><button onClick={() => setNotice('')} aria-label="Dismiss">×</button></div>}
        {error && <div className="error-message"><span>{error}</span><button onClick={() => setError('')} aria-label="Dismiss">×</button></div>}
        {loading && <p className="loading-message">Loading / saving database information...</p>}
        {renderPage()}
      </main>
    </div>
  </div>
}

function App() {
  const [role,setRole] = useState(() => localStorage.getItem('customerId') ? 'customer' : sessionStorage.getItem('localLoopRole') || '')
  const [mode,setMode] = useState('login')
  function choose(next, action) {
    sessionStorage.setItem('localLoopRole',next)
    window.history.replaceState({}, '', next === 'customer' ? '/'+action : '/')
    setMode(action);setRole(next)
  }
  function exit() {sessionStorage.removeItem('localLoopRole');window.history.replaceState({}, '', '/');setRole('')}
  if (!role) return <RoleStart onChoose={choose}/>
  if (role === 'customer') return <CustomerApp onExit={exit}/>
  return <PartnerRiderArea key={role} role={role} mode={mode} onMode={setMode} onExit={exit}/>
}
export default App
