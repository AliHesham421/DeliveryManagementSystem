# LocalLoop — Local Business Delivery and Fulfillment Management System

This repository contains the Spring Boot backend and React customer interface for the team's Local Business Delivery and Fulfillment Management System. The customer implementation covers Member 4's account, cart and checkout responsibilities.

## Customer frontend

- Standalone login page: `/login`
- Standalone registration page: `/register`
- Customer dashboard: `/` (available after login)
- My Profile: edit personal details and change password
- My Addresses: add, edit, delete and set active address
- Payment Cards: add, view and delete eligible saved cards
- Shopping Cart: browse products, add/remove products and update quantities
- My Vouchers: view eligible vouchers and apply them at checkout
- Checkout: Wallet, saved Card or Cash on Delivery

## Run the backend

1. Open the root folder in IntelliJ IDEA.
2. Confirm Java 17 is selected.
3. Confirm `src/main/resources/application.properties` points to your local SQL Server instance and `LocalDeliveryMarketplace_Team_125`.
4. Configure the Microsoft JDBC Windows authentication DLL in IntelliJ VM options if using Windows Integrated Authentication.
5. Run `DeliveryManagementSystemApplication`. The API listens on port 8080.

## Run the frontend

Open PowerShell in `frontend` and run:

```powershell
npm install
npm run dev
```

Open the Vite URL printed in the terminal. Vite proxies `/api` requests to Spring Boot at `localhost:8080`.

## Database scripts

- `database-reference/MS3_Database_Solution.sql` is the team's schema/procedure/function reference. It creates `LocalDeliveryMarketplace_Team_00`; do not run it blindly against the Team_125 database.
- `database-reference/LocalDeliveryMarketplace_Demo_Seed_Data.sql` is optional sample data for an already-created `LocalDeliveryMarketplace_Team_125` database. Review it and take a backup before executing.

## Important

Checkout writes real rows to Orders, SubOrder and Payment, changes cart status, may consume a voucher and may deduct wallet balance. Test only with development data. The supplied schema stores passwords and full card numbers directly; that is a coursework limitation, not a production-safe design.
