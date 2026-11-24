# Member 4 — Customer Account, Cart & Checkout

This project contains the customer-facing React screens and Spring Boot endpoints for Member 4.

## Frontend

Login and registration are separate pages (`/login` and `/register`). After login, the dashboard provides Home, My Profile, My Addresses, Payment Cards, Shopping Cart, My Vouchers and Checkout. All page data is requested from the backend; no hardcoded demo customer is used in these screens.

## Backend endpoints

The customer API is rooted at `/api/customers`. Registration/login/logout establish the customer session. Customer-specific routes are protected by `CustomerSessionInterceptor`. The interceptor validates the customer ID in customer routes and validates ownership of cart IDs in cart routes.

## Existing SQL objects used

- `Customer_Register`
- `CustomerLoginValidation`
- `h_CustomerProfile`
- `h_MyAddresses`
- `h_ZoneList`
- `Add_Customer_Address`
- `Change_Active_Address`
- `Update_Delete_Customer_Address`
- `Add_Card`
- `h_MyCards`
- `Create_Cart`
- `h_MyActiveCart`
- `Add_To_Cart`
- `Remove_From_Cart`
- `h_CartItems`
- `h_MyVouchers`
- `Calculate_Voucher_Discount`
- `Checkout_Cart`

Profile editing, card deletion and direct cart quantity changes have no corresponding stored procedures in the supplied SQL solution, so the repository uses validated SQL statements for those operations.

## Verify before submission

Build the frontend with `npm run build`; compile the backend with Maven; then test all operations against the team's `Team_125` database. In particular, test each checkout payment method only with test data because checkout writes permanent order/payment records and updates wallet/voucher/cart state.
