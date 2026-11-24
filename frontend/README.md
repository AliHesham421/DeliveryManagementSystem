# LocalLoop React frontend

The frontend is a React + Vite application. It has separate URL pages for customer login (`/login`) and registration (`/register`). The customer dashboard is shown only after successful login.

## Start

```powershell
npm install
npm run dev
```

The Vite development server proxies `/api` requests to `http://localhost:8080`, so start the Spring Boot backend as well.

## Customer pages

Home, My Profile, My Addresses, Payment Cards, Shopping Cart, My Vouchers and Checkout. Data is requested from the Spring Boot API; the frontend does not use the earlier hardcoded Maya sample account.
