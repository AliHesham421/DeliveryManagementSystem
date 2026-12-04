-- Member 2 - Admin Zones and Reports

-- h_IsSuperAdmin
CREATE OR ALTER FUNCTION dbo.h_IsSuperAdmin (@admin_id INT) RETURNS BIT AS BEGIN RETURN CASE WHEN EXISTS (SELECT 1 FROM dbo.Admin WHERE admin_id = @admin_id AND role = 'Super Admin') THEN 1 ELSE 0 END; END;
GO


-- h_ZoneList
CREATE OR ALTER VIEW dbo.h_ZoneList AS SELECT zone_id, zone_name, delivery_fee FROM dbo.Zone;
GO


-- Platform_Health_Snapshot
CREATE OR ALTER FUNCTION dbo.Platform_Health_Snapshot()
RETURNS TABLE
AS
RETURN
(
    SELECT
        (SELECT COUNT(*) FROM Business
         WHERE status = 'Active') AS active_businesses,

        (SELECT COUNT(*) FROM Rider r
         JOIN Users u ON u.user_id = r.rider_id
         WHERE r.is_available = 1
         AND u.account_status = 'Active') AS available_riders,

        (SELECT COUNT(*) FROM Orders
         WHERE CAST(order_date AS DATE) = CAST(GETDATE() AS DATE))
         AS orders_today,

        (SELECT CAST(AVG(d.tracking_time * 1.0) AS DECIMAL(10,2))
         FROM Delivery d
         WHERE d.tracking_time IS NOT NULL
         AND CAST(d.delivered_at AS DATE) = CAST(GETDATE() AS DATE))
         AS avg_delivery_time_today,

        (SELECT COUNT(*) FROM Feedback
         WHERE rating <= 2
         AND CAST(feedback_date AS DATE) = CAST(GETDATE() AS DATE))
         AS low_ratings_today
);
GO


-- Reconcile_Order_Totals
CREATE OR ALTER FUNCTION dbo.Reconcile_Order_Totals()
RETURNS TABLE
AS
RETURN
(
    SELECT x.order_id,
           x.expected_total,
           x.total_amount AS order_total,
           p.amount AS payment_amount
    FROM
    (
        SELECT o.order_id,
               o.total_amount,
               ISNULL(
                   (SELECT SUM(s.total_price + s.delivery_fee)
                    FROM SubOrder s
                    WHERE s.order_id = o.order_id), 0
               ) - o.discount_amount AS expected_total
        FROM Orders o
    ) x
    LEFT JOIN Payment p ON p.order_id = x.order_id
    WHERE x.total_amount <> x.expected_total
       OR p.payment_id IS NULL
       OR p.amount <> x.total_amount
);
GO


-- Create_Zone
--Omar Hesham Mohamed_64-20794
CREATE OR ALTER PROCEDURE dbo.Create_Zone
    @zone_name VARCHAR(50),
    @delivery_fee DECIMAL(10,2),
    @super_admin_id INT
AS
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM Admin
        WHERE admin_id = @super_admin_id
          AND role = 'Super Admin'
    )
        RETURN -3;

    IF @zone_name IS NULL OR LTRIM(RTRIM(@zone_name)) = ''
       OR @delivery_fee IS NULL OR @delivery_fee < 0
        RETURN -1;

    SET @zone_name = LTRIM(RTRIM(@zone_name));

    IF EXISTS (
        SELECT 1
        FROM Zone
        WHERE zone_name = @zone_name
    )
        RETURN -2;

    INSERT INTO Zone(zone_name, delivery_fee)
    VALUES(@zone_name, @delivery_fee);

    RETURN 0;
END;
GO


-- Update_Zone_Fee
--Omar Hesham Mohamed_64-20794
CREATE OR ALTER PROCEDURE dbo.Update_Zone_Fee
    @zone_id INT,
    @new_fee DECIMAL(10,2),
    @super_admin_id INT
AS
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM Admin
        WHERE admin_id = @super_admin_id
          AND role = 'Super Admin'
    )
        RETURN -3;

    IF @new_fee IS NULL OR @new_fee < 0
        RETURN -1;

    IF NOT EXISTS (
        SELECT 1
        FROM Zone
        WHERE zone_id = @zone_id
    )
        RETURN -1;

    UPDATE Zone
    SET delivery_fee = @new_fee
    WHERE zone_id = @zone_id;

    RETURN 0;
END;
GO


-- ZoneDeliveryPerformance
CREATE OR ALTER VIEW dbo.ZoneDeliveryPerformance
AS
SELECT z.zone_id,
       z.zone_name,
       COUNT(x.delivery_id) AS delivery_count,
       CAST(AVG(x.tracking_time * 1.0) AS DECIMAL(10,2)) AS avg_tracking_time
FROM Zone z
LEFT JOIN
(
    SELECT d.delivery_id, d.tracking_time, o.zone_id
    FROM Delivery d
    JOIN SubOrder s ON s.suborder_id = d.suborder_id
    JOIN Orders o ON o.order_id = s.order_id
    WHERE s.status = 'Delivered'
) x ON x.zone_id = z.zone_id
GROUP BY z.zone_id, z.zone_name;
GO


-- BusinessesPerZone
--Omar Hesham Mohamed_64-20794
CREATE OR ALTER VIEW dbo.BusinessesPerZone
AS
SELECT
    Z.zone_id,
    Z.zone_name,
    COUNT(B.business_id) AS business_count
FROM Zone Z
LEFT JOIN Business B
    ON Z.zone_id = B.zone_id
    AND B.status = 'Active'
GROUP BY Z.zone_id, Z.zone_name;
GO


-- ZoneOrderReport
--Omar Hesham Mohamed_64-20794
CREATE OR ALTER FUNCTION dbo.ZoneOrderReport
(
    @zone_id INT,
    @from_date DATE,
    @to_date DATE
)
RETURNS @Report TABLE
(
    zone_id INT,
    zone_name VARCHAR(50),
    number_of_orders INT,
    avg_order_total DECIMAL(10,2),
    platform_commission DECIMAL(10,2)
)
AS
BEGIN
    IF @zone_id IS NULL
       OR @from_date IS NULL
       OR @to_date IS NULL
       OR @from_date > @to_date
       OR NOT EXISTS (
            SELECT 1
            FROM Zone
            WHERE zone_id = @zone_id
       )
        RETURN;

    INSERT INTO @Report
    SELECT
        Z.zone_id,
        Z.zone_name,
        (
            SELECT COUNT(*)
            FROM Orders O
            WHERE O.zone_id = Z.zone_id
              AND O.status <> 'Cancelled'
              AND O.order_date >= @from_date
              AND O.order_date < DATEADD(DAY, 1, @to_date)
        ),
        ISNULL((
            SELECT AVG(O.total_amount)
            FROM Orders O
            WHERE O.zone_id = Z.zone_id
              AND O.status <> 'Cancelled'
              AND O.order_date >= @from_date
              AND O.order_date < DATEADD(DAY, 1, @to_date)
        ), 0),
        ISNULL((
            SELECT SUM(S.total_price * 0.10)
            FROM SubOrder S
            INNER JOIN Orders O ON O.order_id = S.order_id
            WHERE O.zone_id = Z.zone_id
              AND O.status <> 'Cancelled'
              AND O.order_date >= @from_date
              AND O.order_date < DATEADD(DAY, 1, @to_date)
              AND S.status <> 'Cancelled'
        ), 0)
    FROM Zone Z
    WHERE Z.zone_id = @zone_id;

    RETURN;
END;
GO


-- Daily_Revenue_Report
--Omar Hesham Mohamed_64-20794
CREATE OR ALTER FUNCTION dbo.Daily_Revenue_Report
(
    @report_date DATE
)
RETURNS @Report TABLE
(
    zone_name VARCHAR(50),
    business_type VARCHAR(20),
    number_of_suborders INT,
    gross_sales DECIMAL(10,2),
    delivery_fees DECIMAL(10,2),
    platform_commission DECIMAL(10,2)
)
AS
BEGIN
    IF @report_date IS NULL
        RETURN;

    INSERT INTO @Report
    SELECT
        Z.zone_name,
        CASE
            WHEN R.business_id IS NOT NULL THEN 'Restaurant'
            WHEN P.business_id IS NOT NULL THEN 'Pharmacy'
        END,
        COUNT(S.suborder_id),
        SUM(S.total_price),
        SUM(S.delivery_fee),
        SUM(S.total_price * 0.10)
    FROM Orders O
    INNER JOIN Zone Z ON O.zone_id = Z.zone_id
    INNER JOIN SubOrder S ON O.order_id = S.order_id
    INNER JOIN Business B ON S.business_id = B.business_id
    LEFT JOIN Restaurant R ON B.business_id = R.business_id
    LEFT JOIN Pharmacy P ON B.business_id = P.business_id
    WHERE O.order_date >= @report_date
      AND O.order_date < DATEADD(DAY, 1, @report_date)
      AND S.status <> 'Cancelled'
    GROUP BY
        Z.zone_name,
        CASE
            WHEN R.business_id IS NOT NULL THEN 'Restaurant'
            WHEN P.business_id IS NOT NULL THEN 'Pharmacy'
        END;

    RETURN;
END;
GO


-- RiderPerformanceSummary
CREATE OR ALTER VIEW dbo.RiderPerformanceSummary
AS
SELECT r.rider_id,
       u.first_name + ' ' + u.last_name AS rider_name,
       z.zone_name,
       COUNT(CASE WHEN s.status = 'Delivered' THEN 1 END) AS completed_deliveries,
       CAST(AVG(d.rider_rating * 1.0) AS DECIMAL(10,2)) AS avg_rating
FROM Rider r
JOIN Users u ON u.user_id = r.rider_id
JOIN Zone z ON z.zone_id = r.zone_id
LEFT JOIN Delivery d ON d.rider_id = r.rider_id
LEFT JOIN SubOrder s ON s.suborder_id = d.suborder_id
GROUP BY r.rider_id, u.first_name, u.last_name, z.zone_name;
GO


-- TopRiders
CREATE OR ALTER FUNCTION dbo.TopRiders
(
    @from_date DATE,
    @to_date DATE
)
RETURNS TABLE
AS
RETURN
(
    SELECT TOP 5
        1 + (
            SELECT COUNT(*)
            FROM (
                SELECT d2.rider_id, COUNT(*) AS cnt
                FROM Delivery d2
                INNER JOIN SubOrder s2
                    ON s2.suborder_id = d2.suborder_id
                    AND s2.status = 'Delivered'
                WHERE CAST(d2.delivered_at AS DATE)
                    BETWEEN @from_date AND @to_date
                GROUP BY d2.rider_id
            ) t2
            WHERE t2.cnt > t.completed_delivery_count
               OR (
                   t2.cnt = t.completed_delivery_count
                   AND t2.rider_id < t.rider_id
               )
        ) AS rider_rank,
        t.rider_id,
        t.rider_name,
        t.completed_delivery_count
    FROM (
        SELECT r.rider_id,
               u.first_name + ' ' + u.last_name AS rider_name,
               COUNT(*) AS completed_delivery_count
        FROM Delivery d
        INNER JOIN SubOrder s
            ON s.suborder_id = d.suborder_id
            AND s.status = 'Delivered'
        INNER JOIN Rider r ON r.rider_id = d.rider_id
        INNER JOIN Users u ON u.user_id = r.rider_id
        WHERE CAST(d.delivered_at AS DATE)
            BETWEEN @from_date AND @to_date
        GROUP BY r.rider_id, u.first_name, u.last_name
    ) t
    WHERE @from_date <= @to_date
    ORDER BY t.completed_delivery_count DESC, t.rider_id ASC
);
GO


-- TopSellingProducts
CREATE OR ALTER VIEW dbo.TopSellingProducts
AS
SELECT TOP 10
       p.product_id,
       p.name AS product_name,
       b.name AS business_name,
       CASE
           WHEN r.business_id IS NOT NULL THEN 'Restaurant'
           ELSE 'Pharmacy'
       END AS business_type,
       SUM(ci.quantity) AS units_sold,
       SUM(ci.quantity * ci.unit_price) AS total_revenue
FROM Orders o
JOIN CartItem ci ON ci.cart_id = o.cart_id
JOIN Product p ON p.product_id = ci.product_id
JOIN SubOrder s ON s.order_id = o.order_id
               AND s.business_id = p.business_id
JOIN Business b ON b.business_id = p.business_id
LEFT JOIN Restaurant r ON r.business_id = b.business_id
WHERE s.status <> 'Cancelled'
GROUP BY p.product_id, p.name, b.name, r.business_id
ORDER BY SUM(ci.quantity) DESC, p.product_id ASC;
GO


-- BusinessRatingsSummary
CREATE OR ALTER VIEW dbo.BusinessRatingsSummary
AS
SELECT b.business_id,
       b.name AS business_name,
       CAST(AVG(f.rating * 1.0) AS DECIMAL(10,2)) AS avg_rating,
       COUNT(f.feedback_id) AS ratings_count
FROM Business b
LEFT JOIN SubOrder s ON s.business_id = b.business_id
LEFT JOIN Feedback f ON f.suborder_id = s.suborder_id
GROUP BY b.business_id, b.name;
GO


-- BusinessSalesReport
CREATE OR ALTER FUNCTION dbo.BusinessSalesReport
(
    @business_id INT,
    @from_date DATE,
    @to_date DATE
)
RETURNS TABLE
AS
RETURN
(
    SELECT p.product_id,
           p.name AS product_name,
           SUM(ci.quantity) AS units_sold,
           SUM(ci.quantity * ci.unit_price) AS revenue_per_product
    FROM Product p
    JOIN CartItem ci ON ci.product_id = p.product_id
    JOIN Orders o ON o.cart_id = ci.cart_id
    JOIN SubOrder s ON s.order_id = o.order_id
                   AND s.business_id = p.business_id
    WHERE p.business_id = @business_id
      AND @from_date <= @to_date
      AND CAST(o.order_date AS DATE) BETWEEN @from_date AND @to_date
      AND s.status <> 'Cancelled'
    GROUP BY p.product_id, p.name
);
GO


-- BusinessFeedbackOverview
CREATE OR ALTER FUNCTION dbo.BusinessFeedbackOverview
(
    @business_id INT
)
RETURNS TABLE
AS
RETURN
(
    SELECT CAST(AVG(f.rating * 1.0) AS DECIMAL(10,2)) AS avg_rating,
           COUNT(f.feedback_id) AS number_of_feedbacks,
           COUNT(CASE WHEN f.rating = 5 THEN 1 END) AS five_star,
           COUNT(CASE WHEN f.rating = 4 THEN 1 END) AS four_star,
           COUNT(CASE WHEN f.rating = 3 THEN 1 END) AS three_star,
           COUNT(CASE WHEN f.rating = 2 THEN 1 END) AS two_star,
           COUNT(CASE WHEN f.rating = 1 THEN 1 END) AS one_star
    FROM Business b
    LEFT JOIN SubOrder s ON s.business_id = b.business_id
    LEFT JOIN Feedback f ON f.suborder_id = s.suborder_id
    WHERE b.business_id = @business_id
);
GO


