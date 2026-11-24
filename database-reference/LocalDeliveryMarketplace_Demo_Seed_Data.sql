/*
Local Delivery Marketplace - Demo Seed Data
Target database: LocalDeliveryMarketplace_Team_125

IMPORTANT:
1. Run this AFTER your database schema, tables, procedures and functions have been created.
2. This script ADDS demo rows. It does not drop or truncate anything.
3. It is designed to be safe to run more than once (uses existence checks).
4. All names, addresses, card numbers and credentials below are TEST DATA.
5. The project schema stores passwords as plain text. These demo passwords are only
   for local coursework testing; do not use them for a real service.
*/

USE LocalDeliveryMarketplace_Team_125;
GO

SET NOCOUNT ON;

BEGIN TRY
    BEGIN TRANSACTION;

    /* ---------------------------------------------------------
       1. ZONES
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Zone WHERE zone_name = 'New Cairo')
        INSERT INTO Zone (zone_name, delivery_fee) VALUES ('New Cairo', 35.00);

    IF NOT EXISTS (SELECT 1 FROM Zone WHERE zone_name = 'Nasr City')
        INSERT INTO Zone (zone_name, delivery_fee) VALUES ('Nasr City', 25.00);

    IF NOT EXISTS (SELECT 1 FROM Zone WHERE zone_name = 'Maadi')
        INSERT INTO Zone (zone_name, delivery_fee) VALUES ('Maadi', 30.00);

    DECLARE @NewCairo INT = (SELECT zone_id FROM Zone WHERE zone_name = 'New Cairo');
    DECLARE @NasrCity INT = (SELECT zone_id FROM Zone WHERE zone_name = 'Nasr City');
    DECLARE @Maadi INT = (SELECT zone_id FROM Zone WHERE zone_name = 'Maadi');

    /* ---------------------------------------------------------
       2. USERS
       Passwords are demo-only because this database schema stores
       the password directly in Users.password.
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'admin.demo')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('System', NULL, 'Administrator', 'admin.demo', 'Admin123!',
             'admin.demo@example.com', '1980-01-15', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'zone.admin')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Zone', NULL, 'Manager', 'zone.admin', 'Zone123!',
             'zone.admin@example.com', '1985-04-20', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'customer.demo')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Ali', 'Demo', 'Customer', 'customer.demo', 'Customer123!',
             'customer.demo@example.com', '2002-06-10', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'customer.two')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Mariam', NULL, 'Hassan', 'customer.two', 'Customer123!',
             'customer.two@example.com', '2001-09-12', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'customer.blocked')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Blocked', NULL, 'Customer', 'customer.blocked', 'Blocked123!',
             'customer.blocked@example.com', '1999-03-08', 'Blacklisted');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'partner.demo')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Omar', NULL, 'Partner', 'partner.demo', 'Partner123!',
             'partner.demo@example.com', '1988-02-11', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'partner.second')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Nour', NULL, 'Partner', 'partner.second', 'Partner123!',
             'partner.second@example.com', '1990-07-19', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'partner.pharmacy')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Salma', NULL, 'Pharmacist', 'partner.pharmacy', 'Partner123!',
             'partner.pharmacy@example.com', '1987-11-03', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'rider.demo')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Youssef', NULL, 'Rider', 'rider.demo', 'Rider123!',
             'rider.demo@example.com', '1995-05-16', 'Active');

    IF NOT EXISTS (SELECT 1 FROM Users WHERE username = 'rider.second')
        INSERT INTO Users
            (first_name, middle_name, last_name, username, password, email, dob, account_status)
        VALUES
            ('Karim', NULL, 'Rider', 'rider.second', 'Rider123!',
             'rider.second@example.com', '1993-08-21', 'Active');

    DECLARE @AdminID INT = (SELECT user_id FROM Users WHERE username = 'admin.demo');
    DECLARE @ZoneAdminID INT = (SELECT user_id FROM Users WHERE username = 'zone.admin');
    DECLARE @CustomerID INT = (SELECT user_id FROM Users WHERE username = 'customer.demo');
    DECLARE @Customer2ID INT = (SELECT user_id FROM Users WHERE username = 'customer.two');
    DECLARE @BlockedCustomerID INT = (SELECT user_id FROM Users WHERE username = 'customer.blocked');
    DECLARE @PartnerID INT = (SELECT user_id FROM Users WHERE username = 'partner.demo');
    DECLARE @Partner2ID INT = (SELECT user_id FROM Users WHERE username = 'partner.second');
    DECLARE @PharmacyPartnerID INT = (SELECT user_id FROM Users WHERE username = 'partner.pharmacy');
    DECLARE @RiderID INT = (SELECT user_id FROM Users WHERE username = 'rider.demo');
    DECLARE @Rider2ID INT = (SELECT user_id FROM Users WHERE username = 'rider.second');

    /* ---------------------------------------------------------
       3. USER PHONES
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @AdminID AND phone = '01000000001')
        INSERT INTO User_Phone VALUES (@AdminID, '01000000001');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @ZoneAdminID AND phone = '01000000002')
        INSERT INTO User_Phone VALUES (@ZoneAdminID, '01000000002');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @CustomerID AND phone = '01000000003')
        INSERT INTO User_Phone VALUES (@CustomerID, '01000000003');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @Customer2ID AND phone = '01000000004')
        INSERT INTO User_Phone VALUES (@Customer2ID, '01000000004');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @PartnerID AND phone = '01000000005')
        INSERT INTO User_Phone VALUES (@PartnerID, '01000000005');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @Partner2ID AND phone = '01000000006')
        INSERT INTO User_Phone VALUES (@Partner2ID, '01000000006');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @PharmacyPartnerID AND phone = '01000000007')
        INSERT INTO User_Phone VALUES (@PharmacyPartnerID, '01000000007');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @RiderID AND phone = '01000000008')
        INSERT INTO User_Phone VALUES (@RiderID, '01000000008');
    IF NOT EXISTS (SELECT 1 FROM User_Phone WHERE user_id = @Rider2ID AND phone = '01000000009')
        INSERT INTO User_Phone VALUES (@Rider2ID, '01000000009');

    /* ---------------------------------------------------------
       4. ROLES: ADMIN, CUSTOMER, PARTNER, RIDER
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Admin WHERE admin_id = @AdminID)
        INSERT INTO Admin (admin_id, role, zone_id) VALUES (@AdminID, 'Super Admin', NULL);

    IF NOT EXISTS (SELECT 1 FROM Admin WHERE admin_id = @ZoneAdminID)
        INSERT INTO Admin (admin_id, role, zone_id) VALUES (@ZoneAdminID, 'Zone Admin', @NewCairo);

    IF NOT EXISTS (SELECT 1 FROM Customer WHERE customer_id = @CustomerID)
        INSERT INTO Customer (customer_id, wallet_balance) VALUES (@CustomerID, 500.00);

    IF NOT EXISTS (SELECT 1 FROM Customer WHERE customer_id = @Customer2ID)
        INSERT INTO Customer (customer_id, wallet_balance) VALUES (@Customer2ID, 250.00);

    IF NOT EXISTS (SELECT 1 FROM Customer WHERE customer_id = @BlockedCustomerID)
        INSERT INTO Customer (customer_id, wallet_balance) VALUES (@BlockedCustomerID, 0.00);

    IF NOT EXISTS (SELECT 1 FROM Partner WHERE partner_id = @PartnerID)
        INSERT INTO Partner (partner_id) VALUES (@PartnerID);

    IF NOT EXISTS (SELECT 1 FROM Partner WHERE partner_id = @Partner2ID)
        INSERT INTO Partner (partner_id) VALUES (@Partner2ID);

    IF NOT EXISTS (SELECT 1 FROM Partner WHERE partner_id = @PharmacyPartnerID)
        INSERT INTO Partner (partner_id) VALUES (@PharmacyPartnerID);

    IF NOT EXISTS (SELECT 1 FROM Rider WHERE rider_id = @RiderID)
        INSERT INTO Rider (rider_id, vehicle_type, plate_no, license_no, is_available, zone_id)
        VALUES (@RiderID, 'Motorcycle', 'DEMO-1001', 'DEMO-LIC-1001', 1, @NewCairo);

    IF NOT EXISTS (SELECT 1 FROM Rider WHERE rider_id = @Rider2ID)
        INSERT INTO Rider (rider_id, vehicle_type, plate_no, license_no, is_available, zone_id)
        VALUES (@Rider2ID, 'Bicycle', 'DEMO-1002', 'DEMO-LIC-1002', 1, @NewCairo);

    /* ---------------------------------------------------------
       5. CUSTOMER ADDRESSES
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Address WHERE customer_id = @CustomerID AND description = 'Home - 12 Example Street, New Cairo')
        INSERT INTO Address (description, is_active, customer_id, zone_id)
        VALUES ('Home - 12 Example Street, New Cairo', 1, @CustomerID, @NewCairo);

    IF NOT EXISTS (SELECT 1 FROM Address WHERE customer_id = @CustomerID AND description = 'Work - Office Park, New Cairo')
        INSERT INTO Address (description, is_active, customer_id, zone_id)
        VALUES ('Work - Office Park, New Cairo', 0, @CustomerID, @NewCairo);

    IF NOT EXISTS (SELECT 1 FROM Address WHERE customer_id = @Customer2ID AND description = 'Home - 8 Example Avenue, Nasr City')
        INSERT INTO Address (description, is_active, customer_id, zone_id)
        VALUES ('Home - 8 Example Avenue, Nasr City', 1, @Customer2ID, @NasrCity);

    DECLARE @CustomerAddressID INT =
        (SELECT TOP 1 address_id FROM Address WHERE customer_id = @CustomerID
         AND description = 'Home - 12 Example Street, New Cairo' ORDER BY address_id);

    DECLARE @CustomerWorkAddressID INT =
        (SELECT TOP 1 address_id FROM Address WHERE customer_id = @CustomerID
         AND description = 'Work - Office Park, New Cairo' ORDER BY address_id);

    DECLARE @Customer2AddressID INT =
        (SELECT TOP 1 address_id FROM Address WHERE customer_id = @Customer2ID
         AND description = 'Home - 8 Example Avenue, Nasr City' ORDER BY address_id);

    /* Ensure the main demo customer's home address is active. */
    UPDATE Address
    SET is_active = CASE WHEN address_id = @CustomerAddressID THEN 1 ELSE 0 END
    WHERE customer_id = @CustomerID;

    /* ---------------------------------------------------------
       6. PAYMENT CARDS (FAKE TEST NUMBERS ONLY)
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Card WHERE customer_id = @CustomerID AND card_no = '4111111111111111')
        INSERT INTO Card (card_no, card_holder_name, expiration_date, customer_id)
        VALUES ('4111111111111111', 'ALI DEMO CUSTOMER', DATEADD(YEAR, 3, CAST(GETDATE() AS DATE)), @CustomerID);

    IF NOT EXISTS (SELECT 1 FROM Card WHERE customer_id = @CustomerID AND card_no = '5555555555554444')
        INSERT INTO Card (card_no, card_holder_name, expiration_date, customer_id)
        VALUES ('5555555555554444', 'ALI DEMO CUSTOMER', DATEADD(YEAR, 4, CAST(GETDATE() AS DATE)), @CustomerID);

    DECLARE @CardID INT =
        (SELECT TOP 1 card_id FROM Card WHERE customer_id = @CustomerID
         AND card_no = '4111111111111111' ORDER BY card_id);

    /* ---------------------------------------------------------
       7. BUSINESSES AND BUSINESS TYPES
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Business WHERE partner_id = @PartnerID)
        INSERT INTO Business
            (name, description, link_website, opening_hour, closing_hour,
             expected_delivery_time, status, partner_id, zone_id)
        VALUES
            ('Local Kitchen', 'Fresh meals prepared daily.', 'https://example.com/local-kitchen',
             '00:00:00', '23:59:59', 35, 'Active', @PartnerID, @NewCairo);

    IF NOT EXISTS (SELECT 1 FROM Business WHERE partner_id = @Partner2ID)
        INSERT INTO Business
            (name, description, link_website, opening_hour, closing_hour,
             expected_delivery_time, status, partner_id, zone_id)
        VALUES
            ('Daily Bakery', 'Bread, pastries and desserts.', 'https://example.com/daily-bakery',
             '00:00:00', '23:59:59', 25, 'Active', @Partner2ID, @NewCairo);

    IF NOT EXISTS (SELECT 1 FROM Business WHERE partner_id = @PharmacyPartnerID)
        INSERT INTO Business
            (name, description, link_website, opening_hour, closing_hour,
             expected_delivery_time, status, partner_id, zone_id)
        VALUES
            ('Care Pharmacy', 'Everyday pharmacy essentials.', 'https://example.com/care-pharmacy',
             '00:00:00', '23:59:59', 30, 'Active', @PharmacyPartnerID, @NewCairo);

    DECLARE @KitchenID INT = (SELECT business_id FROM Business WHERE partner_id = @PartnerID);
    DECLARE @BakeryID INT = (SELECT business_id FROM Business WHERE partner_id = @Partner2ID);
    DECLARE @PharmacyID INT = (SELECT business_id FROM Business WHERE partner_id = @PharmacyPartnerID);

    IF NOT EXISTS (SELECT 1 FROM Restaurant WHERE business_id = @KitchenID)
        INSERT INTO Restaurant (business_id, cuisine_type, food_category)
        VALUES (@KitchenID, 'Egyptian', 'Meals');

    IF NOT EXISTS (SELECT 1 FROM Restaurant WHERE business_id = @BakeryID)
        INSERT INTO Restaurant (business_id, cuisine_type, food_category)
        VALUES (@BakeryID, 'Bakery', 'Desserts');

    IF NOT EXISTS (SELECT 1 FROM Pharmacy WHERE business_id = @PharmacyID)
        INSERT INTO Pharmacy (business_id, pharmacy_type)
        VALUES (@PharmacyID, 'Community Pharmacy');

    IF NOT EXISTS (SELECT 1 FROM Business_Phone WHERE business_id = @KitchenID AND phone = '01100000001')
        INSERT INTO Business_Phone VALUES (@KitchenID, '01100000001');

    IF NOT EXISTS (SELECT 1 FROM Business_Phone WHERE business_id = @BakeryID AND phone = '01100000002')
        INSERT INTO Business_Phone VALUES (@BakeryID, '01100000002');

    IF NOT EXISTS (SELECT 1 FROM Business_Phone WHERE business_id = @PharmacyID AND phone = '01100000003')
        INSERT INTO Business_Phone VALUES (@PharmacyID, '01100000003');

    /* ---------------------------------------------------------
       8. PRODUCTS
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Product WHERE business_id = @KitchenID AND name = 'Grilled Chicken Bowl')
        INSERT INTO Product (name, description, category, price, discount_amount, is_available, business_id)
        VALUES ('Grilled Chicken Bowl', 'Chicken, rice and fresh vegetables.', 'Meals', 180.00, 20.00, 1, @KitchenID);

    IF NOT EXISTS (SELECT 1 FROM Product WHERE business_id = @KitchenID AND name = 'Beef Shawarma Sandwich')
        INSERT INTO Product (name, description, category, price, discount_amount, is_available, business_id)
        VALUES ('Beef Shawarma Sandwich', 'Beef shawarma with tahini sauce.', 'Sandwiches', 125.00, 0.00, 1, @KitchenID);

    IF NOT EXISTS (SELECT 1 FROM Product WHERE business_id = @BakeryID AND name = 'Chocolate Cake Slice')
        INSERT INTO Product (name, description, category, price, discount_amount, is_available, business_id)
        VALUES ('Chocolate Cake Slice', 'Chocolate cake with ganache.', 'Desserts', 90.00, 10.00, 1, @BakeryID);

    IF NOT EXISTS (SELECT 1 FROM Product WHERE business_id = @BakeryID AND name = 'Butter Croissant')
        INSERT INTO Product (name, description, category, price, discount_amount, is_available, business_id)
        VALUES ('Butter Croissant', 'Freshly baked butter croissant.', 'Bakery', 55.00, 0.00, 1, @BakeryID);

    IF NOT EXISTS (SELECT 1 FROM Product WHERE business_id = @PharmacyID AND name = 'Vitamin C')
        INSERT INTO Product (name, description, category, price, discount_amount, is_available, business_id)
        VALUES ('Vitamin C', 'Demo catalogue item; consult a pharmacist.', 'Health', 150.00, 0.00, 1, @PharmacyID);

    DECLARE @ChickenProductID INT = (SELECT product_id FROM Product WHERE business_id = @KitchenID AND name = 'Grilled Chicken Bowl');
    DECLARE @ShawarmaProductID INT = (SELECT product_id FROM Product WHERE business_id = @KitchenID AND name = 'Beef Shawarma Sandwich');
    DECLARE @CakeProductID INT = (SELECT product_id FROM Product WHERE business_id = @BakeryID AND name = 'Chocolate Cake Slice');
    DECLARE @CroissantProductID INT = (SELECT product_id FROM Product WHERE business_id = @BakeryID AND name = 'Butter Croissant');

    /* ---------------------------------------------------------
       9. FAVORITES
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Favorite_Business WHERE customer_id = @CustomerID AND business_id = @KitchenID)
        INSERT INTO Favorite_Business VALUES (@CustomerID, @KitchenID);

    IF NOT EXISTS (SELECT 1 FROM Favorite_Product WHERE customer_id = @CustomerID AND product_id = @ChickenProductID)
        INSERT INTO Favorite_Product VALUES (@CustomerID, @ChickenProductID);

    /* ---------------------------------------------------------
       10. VOUCHERS
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Voucher WHERE promo_code = 'WELCOME15')
        INSERT INTO Voucher (promo_code, is_percentage, amount, expiry_date, status, customer_id)
        VALUES ('WELCOME15', 1, 15.00, DATEADD(DAY, 60, CAST(GETDATE() AS DATE)), 'Unused', @CustomerID);

    IF NOT EXISTS (SELECT 1 FROM Voucher WHERE promo_code = 'SAVE50')
        INSERT INTO Voucher (promo_code, is_percentage, amount, expiry_date, status, customer_id)
        VALUES ('SAVE50', 0, 50.00, DATEADD(DAY, 45, CAST(GETDATE() AS DATE)), 'Unused', @CustomerID);

    IF NOT EXISTS (SELECT 1 FROM Voucher WHERE promo_code = 'MARIAM10')
        INSERT INTO Voucher (promo_code, is_percentage, amount, expiry_date, status, customer_id)
        VALUES ('MARIAM10', 1, 10.00, DATEADD(DAY, 30, CAST(GETDATE() AS DATE)), 'Unused', @Customer2ID);

    /* ---------------------------------------------------------
       11. ACTIVE CART FOR FRONTEND TESTING
       --------------------------------------------------------- */
    DECLARE @ActiveCartID INT =
        (SELECT TOP 1 cart_id FROM Cart
         WHERE customer_id = @CustomerID AND address_id = @CustomerAddressID AND status = 'Active'
         ORDER BY cart_id DESC);

    IF @ActiveCartID IS NULL
    BEGIN
        INSERT INTO Cart (status, created_at, customer_id, address_id)
        VALUES ('Active', GETDATE(), @CustomerID, @CustomerAddressID);
        SET @ActiveCartID = SCOPE_IDENTITY();
    END;

    IF NOT EXISTS (SELECT 1 FROM CartItem WHERE cart_id = @ActiveCartID AND product_id = @ChickenProductID)
        INSERT INTO CartItem (cart_id, product_id, quantity, notes, unit_price)
        VALUES (@ActiveCartID, @ChickenProductID, 1, 'No onions, please.', NULL);

    IF NOT EXISTS (SELECT 1 FROM CartItem WHERE cart_id = @ActiveCartID AND product_id = @CakeProductID)
        INSERT INTO CartItem (cart_id, product_id, quantity, notes, unit_price)
        VALUES (@ActiveCartID, @CakeProductID, 2, NULL, NULL);

    /* ---------------------------------------------------------
       12. A COMPLETED SAMPLE ORDER FOR ORDER HISTORY / REPORTS
       --------------------------------------------------------- */
    DECLARE @HistoryCartID INT =
        (SELECT TOP 1 cart_id FROM Cart
         WHERE customer_id = @CustomerID AND status = 'Checked Out'
           AND created_at < DATEADD(DAY, 1, GETDATE())
         ORDER BY cart_id DESC);

    IF @HistoryCartID IS NULL
    BEGIN
        INSERT INTO Cart (status, created_at, customer_id, address_id)
        VALUES ('Checked Out', DATEADD(DAY, -2, GETDATE()), @CustomerID, @CustomerAddressID);
        SET @HistoryCartID = SCOPE_IDENTITY();

        INSERT INTO CartItem (cart_id, product_id, quantity, notes, unit_price)
        VALUES (@HistoryCartID, @ChickenProductID, 1, NULL, 160.00);
    END;

    DECLARE @HistoryOrderID INT = (SELECT order_id FROM Orders WHERE cart_id = @HistoryCartID);

    IF @HistoryOrderID IS NULL
    BEGIN
        INSERT INTO Orders (order_date, status, discount_amount, total_amount, cart_id, zone_id, voucher_id)
        VALUES (DATEADD(DAY, -2, GETDATE()), 'Delivered', 0.00, 195.00, @HistoryCartID, @NewCairo, NULL);
        SET @HistoryOrderID = SCOPE_IDENTITY();
    END;

    DECLARE @HistorySubOrderID INT =
        (SELECT TOP 1 suborder_id FROM SubOrder
         WHERE order_id = @HistoryOrderID AND business_id = @KitchenID);

    IF @HistorySubOrderID IS NULL
    BEGIN
        INSERT INTO SubOrder (status, total_price, delivery_fee, order_id, business_id)
        VALUES ('Delivered', 160.00, 35.00, @HistoryOrderID, @KitchenID);
        SET @HistorySubOrderID = SCOPE_IDENTITY();
    END;

    IF NOT EXISTS (SELECT 1 FROM Delivery WHERE suborder_id = @HistorySubOrderID)
        INSERT INTO Delivery (assigned_at, picked_up_at, delivered_at, tracking_time,
                              rider_rating, suborder_id, rider_id)
        VALUES (DATEADD(MINUTE, -55, GETDATE()), DATEADD(MINUTE, -40, GETDATE()),
                DATEADD(MINUTE, -10, GETDATE()), 30, 5, @HistorySubOrderID, @RiderID);

    IF NOT EXISTS (SELECT 1 FROM Payment WHERE order_id = @HistoryOrderID)
        INSERT INTO Payment (amount, currency, method, transaction_date, refunded_amount, order_id, card_id)
        VALUES (195.00, 'EGP', 'Card', DATEADD(DAY, -2, GETDATE()), 0.00, @HistoryOrderID, @CardID);

    IF NOT EXISTS (SELECT 1 FROM Feedback WHERE suborder_id = @HistorySubOrderID)
        INSERT INTO Feedback (headline, description, rating, feedback_date, suborder_id)
        VALUES ('Great experience', 'The food arrived in good condition.', 5,
                DATEADD(DAY, -2, GETDATE()), @HistorySubOrderID);

    /* ---------------------------------------------------------
       13. BLACKLIST EXAMPLE FOR ADMIN SCREEN
       --------------------------------------------------------- */
    IF NOT EXISTS (SELECT 1 FROM Blacklist WHERE customer_id = @BlockedCustomerID)
        INSERT INTO Blacklist (customer_id, admin_id, reason)
        VALUES (@BlockedCustomerID, @AdminID, 'Demo record for testing the admin blacklist screen.');

    COMMIT TRANSACTION;

    PRINT 'Demo data inserted successfully.';
    PRINT 'Use the demo accounts listed in the accompanying instructions.';

    /* ---------------------------------------------------------
       14. QUICK SUMMARY
       --------------------------------------------------------- */
    SELECT 'Zones' AS table_name, COUNT(*) AS row_count FROM Zone
    UNION ALL SELECT 'Users', COUNT(*) FROM Users
    UNION ALL SELECT 'Admins', COUNT(*) FROM Admin
    UNION ALL SELECT 'Customers', COUNT(*) FROM Customer
    UNION ALL SELECT 'Partners', COUNT(*) FROM Partner
    UNION ALL SELECT 'Riders', COUNT(*) FROM Rider
    UNION ALL SELECT 'Addresses', COUNT(*) FROM Address
    UNION ALL SELECT 'Cards', COUNT(*) FROM Card
    UNION ALL SELECT 'Businesses', COUNT(*) FROM Business
    UNION ALL SELECT 'Products', COUNT(*) FROM Product
    UNION ALL SELECT 'Vouchers', COUNT(*) FROM Voucher
    UNION ALL SELECT 'Carts', COUNT(*) FROM Cart
    UNION ALL SELECT 'CartItems', COUNT(*) FROM CartItem
    UNION ALL SELECT 'Orders', COUNT(*) FROM Orders
    UNION ALL SELECT 'SubOrders', COUNT(*) FROM SubOrder
    UNION ALL SELECT 'Deliveries', COUNT(*) FROM Delivery
    UNION ALL SELECT 'Payments', COUNT(*) FROM Payment
    UNION ALL SELECT 'Feedback', COUNT(*) FROM Feedback
    ORDER BY table_name;

    /* Login IDs for use in the application */
    SELECT
        @AdminID AS super_admin_id,
        @ZoneAdminID AS zone_admin_id,
        @CustomerID AS demo_customer_id,
        @Customer2ID AS second_customer_id,
        @PartnerID AS partner_id,
        @RiderID AS rider_id,
        @NewCairo AS new_cairo_zone_id,
        @ActiveCartID AS active_cart_id;

END TRY
BEGIN CATCH
    IF @@TRANCOUNT > 0 ROLLBACK TRANSACTION;
    THROW;
END CATCH;
GO
