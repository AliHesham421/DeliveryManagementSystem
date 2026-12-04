-- Member 2 - Admin Zones, Reports and Role Access
-- Source: GUC MS3_Database_Solution.sql (20 November 2026).
-- Original query bodies preserved; only installation syntax/schema adjusted.
-- Run with sqlcmd -b against an existing project database with its base tables.
-- No database or table creation, deletion, or data modifications are executed.
SET XACT_ABORT ON;
BEGIN TRANSACTION;
GO

-- The older MS2 versions of these two functions are multistatement TVFs.
-- SQL Server cannot ALTER them into inline TVFs. Recreate only if necessary.
-- Stop rather than silently remove explicit object-level permissions.
IF EXISTS (
    SELECT 1 FROM sys.database_permissions
    WHERE class = 1 AND major_id IN (
        OBJECT_ID(N'dbo.ZoneOrderReport', N'TF'),
        OBJECT_ID(N'dbo.Daily_Revenue_Report', N'TF')
    )
)
    THROW 50001, 'Existing report function permissions must be reviewed before conversion.', 1;

IF OBJECT_ID(N'dbo.ZoneOrderReport', N'TF') IS NOT NULL
    DROP FUNCTION dbo.ZoneOrderReport;
IF OBJECT_ID(N'dbo.Daily_Revenue_Report', N'TF') IS NOT NULL
    DROP FUNCTION dbo.Daily_Revenue_Report;
GO

-- h_IsSuperAdmin
CREATE OR ALTER FUNCTION dbo.h_IsSuperAdmin (@admin_id INT)
RETURNS BIT
AS
BEGIN
    RETURN CASE WHEN EXISTS (SELECT 1 FROM Admin WHERE admin_id = @admin_id AND role = 'Super Admin')
                THEN 1 ELSE 0 END;
END;
GO

-- h_ZoneList
CREATE OR ALTER VIEW dbo.h_ZoneList
as
select zone_id, zone_name, delivery_fee
from Zone;
GO

-- 4.8.d Platform_Health_Snapshot
CREATE OR ALTER FUNCTION dbo.Platform_Health_Snapshot ()
RETURNS TABLE
AS
RETURN
(
    SELECT (SELECT COUNT(*) FROM Business WHERE status = 'Active') AS active_businesses,
           (SELECT COUNT(*) FROM Rider r JOIN Users u ON u.user_id = r.rider_id
            WHERE r.is_available = 1 AND u.account_status = 'Active') AS available_riders,
           (SELECT COUNT(*) FROM Orders WHERE CAST(order_date AS DATE) = CAST(GETDATE() AS DATE)) AS orders_today,
           (SELECT CAST(AVG(d.tracking_time * 1.0) AS DECIMAL(10,2))
            FROM Delivery d WHERE d.tracking_time IS NOT NULL
              AND CAST(d.delivered_at AS DATE) = CAST(GETDATE() AS DATE)) AS avg_delivery_time_today,
           (SELECT COUNT(*) FROM Feedback
            WHERE rating <= 2 AND CAST(feedback_date AS DATE) = CAST(GETDATE() AS DATE)) AS low_ratings_today
);
GO

-- 4.8.b Reconcile_Order_Totals
CREATE OR ALTER FUNCTION dbo.Reconcile_Order_Totals ()
RETURNS TABLE
as
RETURN
(
    select x.order_id,
           x.expected_total,
           x.total_amount as order_total,
           p.amount as payment_amount
    from (select o.order_id, o.total_amount,
                 isnull((select sum(s.total_price + s.delivery_fee) from SubOrder s
                         where s.order_id = o.order_id), 0) - o.discount_amount as expected_total
          from Orders o) x
    left join Payment p on p.order_id = x.order_id
    where x.total_amount <> x.expected_total
       or p.payment_id is null
       or p.amount <> x.total_amount
);
GO

-- 4.4.f Create_Zone
CREATE OR ALTER PROCEDURE dbo.Create_Zone @zone_name VARCHAR(50), @delivery_fee DECIMAL(10,2), @super_admin_id INT
as
BEGIN
    IF dbo.h_IsSuperAdmin(@super_admin_id) = 0 RETURN -3;
    IF isnull(@zone_name, '') = '' or @delivery_fee is null or @delivery_fee < 0 RETURN -1;
    IF exists (select 1 from Zone where zone_name = @zone_name) RETURN -2;

    insert into Zone (zone_name, delivery_fee) values (@zone_name, @delivery_fee);
    RETURN 0;
END;
GO

-- 4.4.g Update_Zone_Fee
CREATE OR ALTER PROCEDURE dbo.Update_Zone_Fee @zone_id INT, @new_fee DECIMAL(10,2), @super_admin_id INT
AS
BEGIN
    IF dbo.h_IsSuperAdmin(@super_admin_id) = 0 RETURN -3;
    IF @new_fee IS NULL OR @new_fee < 0 OR NOT EXISTS (SELECT 1 FROM Zone WHERE zone_id = @zone_id)
        RETURN -1;

    UPDATE Zone SET delivery_fee = @new_fee WHERE zone_id = @zone_id;
    RETURN 0;
END;
GO

-- 4.2.h ZoneDeliveryPerformance
CREATE OR ALTER VIEW dbo.ZoneDeliveryPerformance
as
select z.zone_id,
       z.zone_name,
       count(x.delivery_id) as delivery_count,
       cast(avg(x.tracking_time * 1.0) as decimal(10,2)) as avg_tracking_time
from Zone z
left join (select d.delivery_id, d.tracking_time, o.zone_id
           from Delivery d
           join SubOrder s on s.suborder_id = d.suborder_id
           join Orders o on o.order_id = s.order_id
           where s.status = 'Delivered') x on x.zone_id = z.zone_id
group by z.zone_id, z.zone_name;
GO

-- 4.2.b BusinessesPerZone
CREATE OR ALTER VIEW dbo.BusinessesPerZone
AS
SELECT z.zone_id, z.zone_name, COUNT(b.business_id) AS business_count
FROM Zone z
LEFT JOIN Business b ON b.zone_id = z.zone_id AND b.status = 'Active'
GROUP BY z.zone_id, z.zone_name;
GO

-- 4.4.l ZoneOrderReport
CREATE OR ALTER FUNCTION dbo.ZoneOrderReport (@zone_id INT, @from_date DATE, @to_date DATE)
RETURNS TABLE
as
RETURN
(
    select z.zone_id,
           z.zone_name,
           count(o.order_id) as number_of_orders,
           CAST(avg(o.total_amount) as DECIMAL(10,2)) as avg_order_total,
           CAST(isnull(sum(o.price), 0) * 0.10 as DECIMAL(10,2)) as platform_commission
    from Zone z
    left join (select od.order_id, od.zone_id, od.total_amount,
                      (select sum(s.total_price) from SubOrder s
                       where s.order_id = od.order_id and s.status <> 'Cancelled') as price
               from Orders od
               where od.status <> 'Cancelled'
                 and CAST(od.order_date as DATE) between @from_date and @to_date) o
           on o.zone_id = z.zone_id
    where z.zone_id = @zone_id and @from_date <= @to_date
    group by z.zone_id, z.zone_name
);
GO

-- 4.4.n Daily_Revenue_Report
CREATE OR ALTER FUNCTION dbo.Daily_Revenue_Report (@report_date DATE)
RETURNS TABLE
AS
RETURN
(
    SELECT z.zone_name,
           CASE WHEN r.business_id IS NOT NULL THEN 'Restaurant' ELSE 'Pharmacy' END AS business_type,
           COUNT(s.suborder_id) AS number_of_suborders,
           SUM(s.total_price) AS gross_sales,
           SUM(s.delivery_fee) AS delivery_fees,
           CAST(SUM(s.total_price) * 0.10 AS DECIMAL(10,2)) AS platform_commission
    FROM Orders o
    JOIN Zone z ON z.zone_id = o.zone_id
    JOIN SubOrder s ON s.order_id = o.order_id AND s.status <> 'Cancelled'
    LEFT JOIN Restaurant r ON r.business_id = s.business_id
    WHERE CAST(o.order_date AS DATE) = @report_date
    GROUP BY z.zone_name, CASE WHEN r.business_id IS NOT NULL THEN 'Restaurant' ELSE 'Pharmacy' END
);
GO

-- 4.2.f RiderPerformanceSummary
CREATE OR ALTER VIEW dbo.RiderPerformanceSummary
as
select r.rider_id,
       u.first_name + ' ' + u.last_name as rider_name,
       z.zone_name,
       count(CASE WHEN s.status = 'Delivered' THEN 1 END) as completed_deliveries,
       CAST(avg(d.rider_rating * 1.0) as DECIMAL(10,2)) as avg_rating
from Rider r
join Users u on u.user_id = r.rider_id
join Zone z on z.zone_id = r.zone_id
left join Delivery d on d.rider_id = r.rider_id
left join SubOrder s on s.suborder_id = d.suborder_id
group by r.rider_id, u.first_name, u.last_name, z.zone_name;
GO

-- 4.4.m TopRiders
CREATE OR ALTER FUNCTION dbo.TopRiders (@from_date date, @to_date date)
returns table
as
return
(
    select top 5
           1 + (select count(*)
                from (select d2.rider_id, count(*) as cnt
                      from Delivery d2
                      inner join SubOrder s2 on s2.suborder_id = d2.suborder_id and s2.status = 'Delivered'
                      where cast(d2.delivered_at as date) between @from_date and @to_date
                      group by d2.rider_id) t2
                where t2.cnt > t.completed_delivery_count
                   or (t2.cnt = t.completed_delivery_count and t2.rider_id < t.rider_id)) as rider_rank,
           t.rider_id,
           t.rider_name,
           t.completed_delivery_count
    from (select r.rider_id,
                 u.first_name + ' ' + u.last_name as rider_name,
                 count(*) as completed_delivery_count
          from Delivery d
          inner join SubOrder s on s.suborder_id = d.suborder_id and s.status = 'Delivered'
          inner join Rider r on r.rider_id = d.rider_id
          inner join Users u on u.user_id = r.rider_id
          where cast(d.delivered_at as date) between @from_date and @to_date
          group by r.rider_id, u.first_name, u.last_name) t
    where @from_date <= @to_date
    order by t.completed_delivery_count desc, t.rider_id asc
);
GO

-- 4.2.g TopSellingProducts
CREATE OR ALTER VIEW dbo.TopSellingProducts
AS
SELECT TOP 10
       p.product_id,
       p.name AS product_name,
       b.name AS business_name,
       CASE WHEN r.business_id IS NOT NULL THEN 'Restaurant' ELSE 'Pharmacy' END AS business_type,
       SUM(ci.quantity) AS units_sold,
       SUM(ci.quantity * ci.unit_price) AS total_revenue
FROM Orders o
JOIN CartItem ci ON ci.cart_id = o.cart_id
JOIN Product p ON p.product_id = ci.product_id
JOIN SubOrder s ON s.order_id = o.order_id AND s.business_id = p.business_id
JOIN Business b ON b.business_id = p.business_id
LEFT JOIN Restaurant r ON r.business_id = b.business_id
WHERE s.status <> 'Cancelled'
GROUP BY p.product_id, p.name, b.name, r.business_id
ORDER BY SUM(ci.quantity) DESC, p.product_id ASC;
GO

-- 4.2.c BusinessRatingsSummary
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

-- 4.5.f BusinessSalesReport
CREATE OR ALTER FUNCTION dbo.BusinessSalesReport (@business_id int, @from_date date, @to_date date)
returns table
as
return
(
    select p.product_id,
           p.name as product_name,
           sum(ci.quantity) as units_sold,
           sum(ci.quantity * ci.unit_price) as revenue_per_product
    from Product p
    join CartItem ci on ci.product_id = p.product_id
    join Orders o on o.cart_id = ci.cart_id
    join SubOrder s on s.order_id = o.order_id and s.business_id = p.business_id
    where p.business_id = @business_id
      and @from_date <= @to_date
      and cast(o.order_date as date) between @from_date and @to_date
      and s.status <> 'Cancelled'
    group by p.product_id, p.name
);
GO

-- 4.5.g BusinessFeedbackOverview
CREATE OR ALTER FUNCTION dbo.BusinessFeedbackOverview (@business_id INT)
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

-- CustomerLoginValidation (official MS3)
CREATE OR ALTER FUNCTION dbo.CustomerLoginValidation (@username varchar(30), @password varchar(30))
returns bit
as
begin
    return case when exists (select 1
                             from Users u join Customer c on c.customer_id = u.user_id
                             where u.username = @username and u.password = @password
                               and u.account_status = 'Active')
                then 1 else 0 end;
end;
GO

-- AdminLoginValidation (official MS3)
CREATE OR ALTER FUNCTION dbo.AdminLoginValidation (@username VARCHAR(30), @password VARCHAR(30))
RETURNS BIT
AS
BEGIN
    RETURN CASE WHEN EXISTS (SELECT 1
                             FROM Users u JOIN Admin a ON a.admin_id = u.user_id
                             WHERE u.username = @username AND u.password = @password
                               AND u.account_status = 'Active')
                THEN 1 ELSE 0 END;
END;
GO

-- h_GetUserId (official MS3)
CREATE OR ALTER FUNCTION dbo.h_GetUserId (@username varchar(30))
returns int
as
begin
    declare @user_id int;
    select @user_id = user_id from Users where username = @username;
    return @user_id;
end;
GO

-- h_AdminProfile (official MS3)
CREATE OR ALTER FUNCTION dbo.h_AdminProfile (@admin_id INT)
RETURNS TABLE
AS
RETURN
(
    SELECT a.admin_id,
           u.first_name + ' ' + u.last_name AS admin_name,
           a.role,
           a.zone_id,
           z.zone_name
    FROM Admin a
    INNER JOIN Users u ON u.user_id = a.admin_id
    LEFT JOIN Zone z ON z.zone_id = a.zone_id
    WHERE a.admin_id = @admin_id
);
GO

COMMIT TRANSACTION;
GO
