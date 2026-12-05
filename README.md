# LocalLoop — Local Business Delivery and Fulfillment Management System

This repository contains the Spring Boot backend and React customer interface for the team's Local Business Delivery and Fulfillment Management System. The customer implementation covers Member 4's account, cart and checkout responsibilities.

## Customer frontend

- Standalone login page: `/login`
- Standalone registration page: `/register`
- Customer dashboard: `/` (available after login)
- My Profile: view account details and change password
- My Addresses: add, edit, delete and set active address
- Payment Cards: add and view saved cards
- Shopping Cart: browse products, add and remove products, and choose quantities when adding items
- My Vouchers: view eligible vouchers and apply them at checkout
- Checkout: Wallet, saved Card or Cash on Delivery

## Admin portal

Choose Admin sign-in on the start page. The home page shows your name and role, plus your assigned zone for Zone Admin accounts. Use the portal menu for pending approvals, business profiles, vouchers, the blacklist and reports. Super Admins can also manage admin accounts, assign zones and change delivery zones and fees.

## Initialize SQL Server

Start a local SQL Server instance that accepts connections on port 1433. Use an account authorized to create a development database. Run the setup script from the project root with the schema and seed supplied on CMS.

```powershell
.\database-reference\Initialize-LocalLoop.ps1 -SchemaFile 'C:\path\to\MS3_Database_Solution.sql' -SeedFile 'C:\path\to\seed_data.sql'
```

The script runs the supplied schema, seed and `database-reference/Team_125.sql` in that order against one catalog. Its default catalog is `LocalDeliveryMarketplace_Team_125`, which matches Spring Boot. For a different catalog or instance, set `SPRING_DATASOURCE_URL` in the run configuration. For an existing database created from the supplied MS3 schema, run `Team_125.sql` against that same catalog to install or update the project helpers.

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

## Important

Checkout writes real rows to Orders, SubOrder and Payment, changes cart status, may consume a voucher and may deduct wallet balance. Test only with development data. The supplied schema stores passwords and full card numbers directly; that is a coursework limitation, not a production-safe design.
