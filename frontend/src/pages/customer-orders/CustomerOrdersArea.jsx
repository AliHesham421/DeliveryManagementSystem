import { useState } from 'react'
import BrowseBusinesses from './BrowseBusinesses.jsx'
import BusinessPage from './BusinessPage.jsx'
import MyFavorites from './MyFavorites.jsx'
import MyOrders from './MyOrders.jsx'
import OrderDetails from './OrderDetails.jsx'
import './CustomerOrders.css'

// Member 5 (Layla Elfadali 64-7029) - section 3.6 of Milestone 3.
// App.jsx shows this component for the sidebar items "Find Businesses", "Favorites" and "My Orders".
// Inside it we remember which business or order is open, so the user can go in and come back.

export default function CustomerOrdersArea({ page, customerId, showNotice, showError, onSessionExpired, goToPage }) {
  const [businessId, setBusinessId] = useState(null)
  const [orderId, setOrderId] = useState(null)

  function handleError(error) {
    if (error.status === 401) onSessionExpired()
    else showError(error.message)
  }

  const shared = { customerId, showNotice, onError: handleError, goToPage }

  if (businessId) {
    return <BusinessPage {...shared} businessId={businessId} onBack={() => setBusinessId(null)} />
  }
  if (orderId) {
    return <OrderDetails {...shared} orderId={orderId} onBack={() => setOrderId(null)} />
  }

  if (page === 'Find Businesses') return <BrowseBusinesses {...shared} onOpenBusiness={setBusinessId} />
  if (page === 'Favorites') return <MyFavorites {...shared} onOpenBusiness={setBusinessId} />
  return <MyOrders {...shared} onOpenOrder={setOrderId} />
}
