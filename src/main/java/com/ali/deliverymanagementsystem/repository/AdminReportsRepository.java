package com.ali.deliverymanagementsystem.repository;

import com.ali.deliverymanagementsystem.dto.ZoneDTO;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.ali.deliverymanagementsystem.dto.PlatformHealthDTO;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Types;
import java.util.List;
import com.ali.deliverymanagementsystem.dto.FinancialReconciliationDTO;
import com.ali.deliverymanagementsystem.dto.ZonePerformanceDTO;
import com.ali.deliverymanagementsystem.dto.BusinessesPerZoneDTO;
import com.ali.deliverymanagementsystem.dto.ZoneOrderReportDTO;
import com.ali.deliverymanagementsystem.dto.ZoneComparisonRow;

import java.time.LocalDate;
import java.sql.Date;
import com.ali.deliverymanagementsystem.dto.DailyRevenueDTO;
import com.ali.deliverymanagementsystem.dto.RiderPerformanceDTO;
import com.ali.deliverymanagementsystem.dto.TopRiderDTO;
import com.ali.deliverymanagementsystem.dto.TopSellingProductDTO;
import com.ali.deliverymanagementsystem.dto.BusinessRatingsDTO;
import com.ali.deliverymanagementsystem.dto.BusinessSalesDTO;
import com.ali.deliverymanagementsystem.dto.BusinessFeedbackDTO;

@Repository
public class AdminReportsRepository {

    private final JdbcTemplate jdbcTemplate;

    public AdminReportsRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // View all delivery zones
    public List<ZoneDTO> getZones() {

        String sql = "SELECT * FROM dbo.h_ZoneList";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            ZoneDTO zone = new ZoneDTO();

            zone.setZoneId(rs.getInt("zone_id"));
            zone.setZoneName(rs.getString("zone_name"));
            zone.setDeliveryFee(rs.getBigDecimal("delivery_fee"));

            return zone;
        });
    }

    // Create a new delivery zone
    public int createZone(String zoneName,
                          BigDecimal deliveryFee,
                          int superAdminId) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {

            try (CallableStatement cs = connection.prepareCall(
                    "{? = call dbo.Create_Zone(?, ?, ?)}")) {

                cs.registerOutParameter(1, Types.INTEGER);

                cs.setString(2, zoneName);
                cs.setBigDecimal(3, deliveryFee);
                cs.setInt(4, superAdminId);

                cs.execute();

                return cs.getInt(1);
            }
        });
    }

    // Update delivery fee
    public int updateZoneFee(int zoneId,
                             BigDecimal newFee,
                             int superAdminId) {

        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {

            try (CallableStatement cs = connection.prepareCall(
                    "{? = call dbo.Update_Zone_Fee(?, ?, ?)}")) {

                cs.registerOutParameter(1, Types.INTEGER);

                cs.setInt(2, zoneId);
                cs.setBigDecimal(3, newFee);
                cs.setInt(4, superAdminId);

                cs.execute();

                return cs.getInt(1);
            }
        });
    }
    public PlatformHealthDTO getPlatformHealth() {

        String sql = "SELECT * FROM dbo.Platform_Health_Snapshot()";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            PlatformHealthDTO health = new PlatformHealthDTO();

            health.setActiveBusinesses(
                    rs.getInt("active_businesses"));

            health.setAvailableRiders(
                    rs.getInt("available_riders"));

            health.setOrdersToday(
                    rs.getInt("orders_today"));

            health.setAvgDeliveryTimeToday(
                    rs.getBigDecimal("avg_delivery_time_today"));

            health.setLowRatingsToday(
                    rs.getInt("low_ratings_today"));

            return health;
        });
    }
    public List<FinancialReconciliationDTO> getFinancialReconciliation() {

        String sql = "SELECT * FROM dbo.Reconcile_Order_Totals()";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            FinancialReconciliationDTO report =
                    new FinancialReconciliationDTO();

            report.setOrderId(
                    rs.getInt("order_id"));

            report.setExpectedTotal(
                    rs.getBigDecimal("expected_total"));

            report.setOrderTotal(
                    rs.getBigDecimal("order_total"));

            report.setPaymentAmount(
                    rs.getBigDecimal("payment_amount"));

            return report;
        });
    }
    public List<ZoneComparisonRow> getZoneComparison(LocalDate fromDate, LocalDate toDate) {
        String sql = "SELECT * FROM dbo.h_ZoneComparison(?, ?) ORDER BY zone_name, zone_id";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new ZoneComparisonRow(rs.getInt("zone_id"),
                rs.getString("zone_name"), rs.getInt("active_businesses"), rs.getInt("businesses_with_orders"),
                rs.getInt("number_of_orders"), rs.getInt("delivery_count"), rs.getBigDecimal("avg_tracking_time"),
                rs.getBigDecimal("platform_commission")), Date.valueOf(fromDate), Date.valueOf(toDate));
    }

    public List<ZonePerformanceDTO> getZonePerformance() {

        String sql = "SELECT * FROM dbo.ZoneDeliveryPerformance";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            ZonePerformanceDTO zone = new ZonePerformanceDTO();

            zone.setZoneId(rs.getInt("zone_id"));

            zone.setZoneName(rs.getString("zone_name"));

            zone.setDeliveryCount(rs.getInt("delivery_count"));

            zone.setAvgTrackingTime(
                    rs.getBigDecimal("avg_tracking_time"));

            return zone;
        });
    }
    public List<BusinessesPerZoneDTO> getBusinessesPerZone() {

        String sql = "SELECT * FROM dbo.BusinessesPerZone";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            BusinessesPerZoneDTO zone = new BusinessesPerZoneDTO();

            zone.setZoneId(rs.getInt("zone_id"));

            zone.setZoneName(rs.getString("zone_name"));

            zone.setBusinessCount(rs.getInt("business_count"));

            return zone;
        });
    }
    public List<ZoneOrderReportDTO> getZoneOrderReport(
            int zoneId,
            LocalDate fromDate,
            LocalDate toDate) {

        String sql = "SELECT * FROM dbo.ZoneOrderReport(?, ?, ?)";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            ZoneOrderReportDTO report = new ZoneOrderReportDTO();

            report.setZoneId(rs.getInt("zone_id"));

            report.setZoneName(rs.getString("zone_name"));

            report.setNumberOfOrders(
                    rs.getInt("number_of_orders"));

            report.setAvgOrderTotal(
                    rs.getBigDecimal("avg_order_total"));

            report.setPlatformCommission(
                    rs.getBigDecimal("platform_commission"));

            return report;

        }, zoneId, Date.valueOf(fromDate), Date.valueOf(toDate));
    }
    public List<DailyRevenueDTO> getDailyRevenue(LocalDate date) {

        String sql = "SELECT * FROM dbo.Daily_Revenue_Report(?)";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            DailyRevenueDTO report = new DailyRevenueDTO();

            report.setZoneName(
                    rs.getString("zone_name"));

            report.setBusinessType(
                    rs.getString("business_type"));

            report.setNumberOfSuborders(
                    rs.getInt("number_of_suborders"));

            report.setGrossSales(
                    rs.getBigDecimal("gross_sales"));

            report.setDeliveryFees(
                    rs.getBigDecimal("delivery_fees"));

            report.setPlatformCommission(
                    rs.getBigDecimal("platform_commission"));

            return report;

        }, Date.valueOf(date));
    }
    public List<RiderPerformanceDTO> getRiderPerformance() {

        String sql = "SELECT * FROM dbo.RiderPerformanceSummary";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            RiderPerformanceDTO rider = new RiderPerformanceDTO();

            rider.setRiderId(rs.getInt("rider_id"));

            rider.setRiderName(rs.getString("rider_name"));

            rider.setZoneName(rs.getString("zone_name"));

            rider.setCompletedDeliveries(
                    rs.getInt("completed_deliveries"));

            rider.setAvgRating(
                    rs.getBigDecimal("avg_rating"));

            return rider;
        });
    }
    public List<TopRiderDTO> getTopRiders(
            LocalDate fromDate,
            LocalDate toDate) {

        String sql = "SELECT * FROM dbo.TopRiders(?, ?) ORDER BY rider_rank";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            TopRiderDTO rider = new TopRiderDTO();

            rider.setRiderRank(rs.getInt("rider_rank"));

            rider.setRiderId(rs.getInt("rider_id"));

            rider.setRiderName(rs.getString("rider_name"));

            rider.setCompletedDeliveryCount(
                    rs.getInt("completed_delivery_count"));

            return rider;

        }, Date.valueOf(fromDate), Date.valueOf(toDate));
    }
    public List<TopSellingProductDTO> getTopSellingProducts() {

        String sql = "SELECT * FROM dbo.TopSellingProducts " +
                "ORDER BY units_sold DESC, product_id ASC";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            TopSellingProductDTO product =
                    new TopSellingProductDTO();

            product.setProductId(
                    rs.getInt("product_id"));

            product.setProductName(
                    rs.getString("product_name"));

            product.setBusinessName(
                    rs.getString("business_name"));

            product.setBusinessType(
                    rs.getString("business_type"));

            product.setUnitsSold(
                    rs.getInt("units_sold"));

            product.setTotalRevenue(
                    rs.getBigDecimal("total_revenue"));

            return product;
        });
    }
    public List<BusinessRatingsDTO> getBusinessRatings() {

        String sql = "SELECT * FROM dbo.BusinessRatingsSummary";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            BusinessRatingsDTO business = new BusinessRatingsDTO();

            business.setBusinessId(rs.getInt("business_id"));

            business.setBusinessName(rs.getString("business_name"));

            business.setAvgRating(rs.getBigDecimal("avg_rating"));

            business.setRatingsCount(rs.getInt("ratings_count"));

            return business;
        });
    }
    public List<BusinessSalesDTO> getBusinessSales(
            int businessId,
            LocalDate fromDate,
            LocalDate toDate) {

        String sql = "SELECT * FROM dbo.BusinessSalesReport(?, ?, ?)";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            BusinessSalesDTO sales = new BusinessSalesDTO();

            sales.setProductId(rs.getInt("product_id"));

            sales.setProductName(rs.getString("product_name"));

            sales.setUnitsSold(rs.getInt("units_sold"));

            sales.setRevenuePerProduct(
                    rs.getBigDecimal("revenue_per_product"));

            return sales;

        }, businessId, Date.valueOf(fromDate), Date.valueOf(toDate));
    }
    public BusinessFeedbackDTO getBusinessFeedback(int businessId) {

        String sql = "SELECT * FROM dbo.BusinessFeedbackOverview(?)";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            BusinessFeedbackDTO feedback = new BusinessFeedbackDTO();

            feedback.setAvgRating(rs.getBigDecimal("avg_rating"));

            feedback.setNumberOfFeedbacks(
                    rs.getInt("number_of_feedbacks"));

            feedback.setFiveStar(rs.getInt("five_star"));

            feedback.setFourStar(rs.getInt("four_star"));

            feedback.setThreeStar(rs.getInt("three_star"));

            feedback.setTwoStar(rs.getInt("two_star"));

            feedback.setOneStar(rs.getInt("one_star"));

            return feedback;

        }, businessId);
    }
    public boolean businessExists(int businessId) {

        String sql = "SELECT COUNT(*) FROM dbo.Business WHERE business_id = ?";

        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, businessId);

        return count != null && count > 0;
    }

}
