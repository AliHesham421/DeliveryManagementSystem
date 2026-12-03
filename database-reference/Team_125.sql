-- Team 125 - our own helpers for the website (Milestone 3)
-- Run this AFTER the given database script and seed_data.sql.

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
