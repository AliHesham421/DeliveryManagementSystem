-- Read-only result contract checks for official GUC MS3 admin reports.
-- Run after AdminReports_Migration.sql with sqlcmd -b.
SET NOCOUNT ON;
DECLARE @zone_id INT = (SELECT MIN(zone_id) FROM dbo.Zone);
DECLARE @business_id INT = (SELECT MIN(business_id) FROM dbo.Business);
DECLARE @admin_id INT = (SELECT MIN(admin_id) FROM dbo.Admin);
DECLARE @report_date DATE = COALESCE((SELECT MAX(CAST(order_date AS DATE)) FROM dbo.Orders), CAST(GETDATE() AS DATE));
DECLARE @from_date DATE = COALESCE((SELECT MIN(CAST(order_date AS DATE)) FROM dbo.Orders), @report_date);

SELECT active_businesses, available_riders, orders_today, avg_delivery_time_today, low_ratings_today FROM dbo.Platform_Health_Snapshot();
SELECT order_id, expected_total, order_total, payment_amount FROM dbo.Reconcile_Order_Totals();
SELECT zone_id, zone_name, delivery_fee FROM dbo.h_ZoneList;
SELECT zone_id, zone_name, delivery_count, avg_tracking_time FROM dbo.ZoneDeliveryPerformance;
SELECT zone_id, zone_name, business_count FROM dbo.BusinessesPerZone;
SELECT zone_id, zone_name, number_of_orders, avg_order_total, platform_commission FROM dbo.ZoneOrderReport(@zone_id, @from_date, @report_date);
SELECT zone_name, business_type, number_of_suborders, gross_sales, delivery_fees, platform_commission FROM dbo.Daily_Revenue_Report(@report_date);
SELECT rider_id, rider_name, zone_name, completed_deliveries, avg_rating FROM dbo.RiderPerformanceSummary;
SELECT rider_rank, rider_id, rider_name, completed_delivery_count FROM dbo.TopRiders(@from_date, @report_date) ORDER BY rider_rank;
SELECT product_id, product_name, business_name, business_type, units_sold, total_revenue FROM dbo.TopSellingProducts ORDER BY units_sold DESC, product_id;
SELECT business_id, business_name, avg_rating, ratings_count FROM dbo.BusinessRatingsSummary;
SELECT product_id, product_name, units_sold, revenue_per_product FROM dbo.BusinessSalesReport(@business_id, @from_date, @report_date);
SELECT avg_rating, number_of_feedbacks, five_star, four_star, three_star, two_star, one_star FROM dbo.BusinessFeedbackOverview(@business_id);
SELECT admin_id, admin_name, role, zone_id, zone_name FROM dbo.h_AdminProfile(@admin_id);
IF OBJECT_ID(N'dbo.Create_Zone', N'P') IS NULL OR OBJECT_ID(N'dbo.Update_Zone_Fee', N'P') IS NULL
    THROW 50002, 'Missing zone procedures', 1;
IF dbo.AdminLoginValidation(NULL, NULL) <> 0 OR dbo.CustomerLoginValidation(NULL, NULL) <> 0
    THROW 50003, 'Login validation failed to reject missing credentials', 1;
SELECT dbo.h_GetUserId(NULL) AS null_user_id, dbo.h_IsSuperAdmin(@admin_id) AS first_admin_is_super_admin;
PRINT 'Official MS3 report result contracts checked.';
