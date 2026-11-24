# LocalLoop Customer Frontend Guide

## Customer pages included

- `/login` — standalone customer login page.
- `/register` — standalone customer registration page.
- `/` — customer dashboard after login.
- My Profile — reads and updates the signed-in customer's profile.
- My Addresses — add, edit, delete and activate delivery addresses; zones are loaded from SQL Server.
- Payment Cards — add, list and delete cards (a card linked to a payment cannot be deleted).
- Shopping Cart — view active cart, add products, change quantities and remove products.
- My Vouchers — view available vouchers and their expiry/discount values.
- Checkout — use Wallet, Card or Cash and submit through `Checkout_Cart`.

## Run locally

1. Start SQL Server and make sure `LocalDeliveryMarketplace_Team_125` exists with the Milestone 3 schema, procedures, functions and views.
2. Check `src/main/resources/application.properties` for the correct SQL Server host, port, database and authentication settings.
3. Start `DeliveryManagementSystemApplication` in IntelliJ. It listens on port 8080.
4. Open PowerShell in the `frontend` folder.
5. Run `npm install` once, then `npm run dev`.
6. Open the Vite URL printed in the terminal (usually `http://localhost:5173`).
7. Create an account from the registration page or sign in with an existing customer.

## Session behavior

Login creates a server-side HTTP session. The frontend sends requests with cookies enabled. The session is checked by `CustomerSessionInterceptor`; a customer cannot use another customer's numeric customer ID or another customer's cart ID through the protected customer routes. Logging out invalidates the server session.

## Database behavior

Existing Milestone 3 procedures and functions are used for registration, login, addresses, cards, cart operations, vouchers and checkout. The SQL solution does not provide dedicated procedures for profile editing, deleting a card, or setting a cart quantity directly; those three operations are implemented in the repository with ownership/validation checks and transactional handling where appropriate.

## Important testing notes

- Use test data in a development database.
- Checkout creates a real order, payment record and suborders, and may consume a voucher or wallet balance.
- The database schema stores raw card numbers and plain-text passwords. This is a coursework schema, not a production payment/authentication design. Use only fake test data; production systems require password hashing and a PCI-compliant payment provider/tokenization.
- Customer pages use Egyptian pounds (EGP).
- Order history, feedback and delivery tracking belong to the other assigned customer/order workstreams unless your team has explicitly reassigned them.
