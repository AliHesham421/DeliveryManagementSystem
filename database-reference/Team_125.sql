-- Team 125 - our own helpers for the website (Milestone 3)
-- Run this AFTER the given database script and seed_data.sql.

CREATE OR ALTER VIEW dbo.h_CatalogProducts
AS
SELECT p.product_id, p.name AS product_name, p.description, p.category,
       p.price, p.discount_amount, p.price - p.discount_amount AS final_price,
       b.business_id, b.name AS business_name, b.zone_id, z.zone_name
FROM dbo.Product p
JOIN dbo.Business b ON b.business_id = p.business_id
JOIN dbo.Zone z ON z.zone_id = b.zone_id
WHERE p.is_available = 1 AND b.status = 'Active';
GO

CREATE OR ALTER FUNCTION dbo.h_CustomerAccount (@customer_id INT)
RETURNS TABLE
AS
RETURN
(
    SELECT c.customer_id, u.first_name, u.middle_name, u.last_name, u.username, u.email, u.dob,
           (SELECT TOP (1) p.phone FROM dbo.User_Phone p WHERE p.user_id = u.user_id ORDER BY p.phone) AS phone
    FROM dbo.Users u
    JOIN dbo.Customer c ON c.customer_id = u.user_id
    WHERE c.customer_id = @customer_id
);
GO

-- Layla Elfadali 64-7029
-- Product categories a customer can browse by (only products that can be ordered).
CREATE OR ALTER VIEW h_ProductCategories
AS
SELECT DISTINCT p.category
FROM Product p
INNER JOIN Business b ON b.business_id = p.business_id
WHERE p.is_available = 1
  AND b.status = 'Active';
GO

-- Layla Elfadali 64-7029
-- The businesses in my favorites (My_Favorites only lists products).
CREATE OR ALTER FUNCTION h_MyFavoriteBusinesses (@customer_id INT)
RETURNS TABLE
AS
RETURN
(
    SELECT b.business_id,
           b.name AS business_name,
           z.zone_name,
           b.status
    FROM Favorite_Business fb
    INNER JOIN Business b ON b.business_id = fb.business_id
    INNER JOIN Zone z ON z.zone_id = b.zone_id
    WHERE fb.customer_id = @customer_id
);
GO

CREATE OR ALTER FUNCTION dbo.h_ZoneComparison (@from_date DATE, @to_date DATE)
RETURNS TABLE
AS
RETURN
(
    SELECT z.zone_id, z.zone_name, bp.business_count AS active_businesses,
           activity.business_count AS businesses_with_orders, orders.number_of_orders,
           timings.delivery_count, timings.avg_tracking_time, orders.platform_commission
    FROM dbo.Zone z
    CROSS APPLY dbo.ZoneOrderReport(z.zone_id, @from_date, @to_date) orders
    JOIN dbo.BusinessesPerZone bp ON bp.zone_id = z.zone_id
    CROSS APPLY (
        SELECT COUNT(DISTINCT s.business_id) AS business_count
        FROM dbo.Orders o
        JOIN dbo.SubOrder s ON s.order_id = o.order_id
        WHERE o.zone_id = z.zone_id AND o.status <> 'Cancelled' AND s.status <> 'Cancelled'
          AND CAST(o.order_date AS DATE) BETWEEN @from_date AND @to_date
    ) activity
    CROSS APPLY (
        SELECT COUNT(d.delivery_id) AS delivery_count,
               CAST(AVG(d.tracking_time * 1.0) AS DECIMAL(10,2)) AS avg_tracking_time
        FROM dbo.Orders o
        JOIN dbo.SubOrder s ON s.order_id = o.order_id
        JOIN dbo.Delivery d ON d.suborder_id = s.suborder_id
        WHERE o.zone_id = z.zone_id AND s.status = 'Delivered'
          AND CAST(d.delivered_at AS DATE) BETWEEN @from_date AND @to_date
    ) timings
);
GO

CREATE OR ALTER FUNCTION dbo.h_CheckoutQuote (@cart_id INT, @voucher_id INT)
RETURNS TABLE
AS
RETURN
(
    WITH business_prices AS (
        SELECT b.business_id, b.name AS business_name, z.delivery_fee,
               CAST(SUM(i.quantity * (p.price - p.discount_amount)) AS DECIMAL(10,2)) AS business_subtotal
        FROM dbo.Cart c
        JOIN dbo.CartItem i ON i.cart_id = c.cart_id
        JOIN dbo.Product p ON p.product_id = i.product_id
        JOIN dbo.Business b ON b.business_id = p.business_id
        JOIN dbo.Address a ON a.address_id = c.address_id
        JOIN dbo.Zone z ON z.zone_id = a.zone_id
        WHERE c.cart_id = @cart_id AND c.status = 'Active'
          AND c.address_id = dbo.h_ActiveAddress(c.customer_id)
          AND (@voucher_id IS NULL OR EXISTS (
              SELECT 1 FROM dbo.Voucher v
              WHERE v.voucher_id = @voucher_id AND v.customer_id = c.customer_id
                AND v.status = 'Unused' AND v.expiry_date >= CAST(GETDATE() AS DATE)
          ))
        GROUP BY b.business_id, b.name, z.delivery_fee
    ), prices AS (
        SELECT business_id, business_name, business_subtotal, delivery_fee,
               CAST(SUM(business_subtotal) OVER () AS DECIMAL(10,2)) AS subtotal,
               CAST(SUM(delivery_fee) OVER () AS DECIMAL(10,2)) AS total_fees
        FROM business_prices
    )
    SELECT price.*, discount.amount AS voucher_discount,
           CAST(price.subtotal + price.total_fees - discount.amount AS DECIMAL(10,2)) AS total
    FROM prices price
    CROSS APPLY (VALUES (dbo.Calculate_Voucher_Discount(@voucher_id, price.subtotal))) discount(amount)
);
GO
