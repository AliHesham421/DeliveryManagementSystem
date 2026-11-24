# Customer integration changes

This update extends the customer integration package using the uploaded `MS3_Database_Solution.sql` as the schema reference.

## Added backend functionality

- Customer account details endpoint and profile update endpoint.
- Product catalogue endpoint using `Product`, `Business`, and `Zone` tables; only available products from active businesses are returned.
- Delivery zone endpoint using `h_ZoneList`.
- Saved-card deletion, restricted to the owning customer and blocked when the card is already referenced by `Payment`.
- Cart quantity update (absolute quantity 1–10), validating cart ownership, active cart/address, product/business availability and zone compatibility.
- Voucher calculation now validates that the voucher belongs to the requesting customer and is unused/unexpired.
- Login creates a server-side HTTP session and returns the customer ID; logout invalidates the session.
- Request interceptor enforces the logged-in customer ID and validates cart ownership for cart-ID routes.
- Removed the unused Spring Data JPA dependency. The application uses JdbcTemplate, not JPA entities; removing it prevents Hibernate from trying to open a second database connection at startup.

## Frontend changes

- Login form and logout action.
- Profile edit form.
- Products loaded on Home and selectable from the cart page.
- Zone dropdown loaded from SQL Server on the address page.
- Delete saved card action.
- Increase/decrease cart quantity controls.
- Voucher calculation uses the customer-scoped API route.

## Validation status

The code was prepared against the supplied schema and the existing API code. This environment could not reach Maven Central to download the Maven wrapper distribution or install the platform-specific Vite native binding, and it cannot connect to your local SQL Server. Therefore, do not treat this package as compiled or database-tested here. Run the verification steps in `CUSTOMER_FRONTEND_GUIDE.md` on your Windows machine.
