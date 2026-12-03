package com.ali.deliverymanagementsystem.repository;

import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Types;
import java.util.List;
import java.util.Map;

// Member 5: browsing, favorites, orders and feedback (Milestone 3, section 3.6)
@Repository
public class CustomerOrdersRepository {

    private final JdbcTemplate jdbcTemplate;

    public CustomerOrdersRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---------- 3.6 a) search and browse ----------

    public List<Map<String, Object>> searchBusinesses(int customerId, String keyword) {
        String sql = """
                SELECT s.business_id, s.business_name, s.priority,
                       r.avg_rating, r.ratings_count
                FROM dbo.Search_Platform(?, ?) s
                LEFT JOIN dbo.BusinessRatingsSummary r ON r.business_id = s.business_id
                ORDER BY s.priority, s.business_id
                """;
        return jdbcTemplate.queryForList(sql, customerId, keyword);
    }

    public List<String> getCategories() {
        return jdbcTemplate.queryForList(
                "SELECT category FROM dbo.h_ProductCategories ORDER BY category", String.class);
    }

    public Integer getActiveAddressId(int customerId) {
        List<Integer> ids = jdbcTemplate.queryForList(
                "SELECT active_address_id FROM dbo.h_CustomerProfile(?)", Integer.class, customerId);
        return ids.isEmpty() ? null : ids.get(0);
    }

    public List<Map<String, Object>> browseByCategory(int addressId, String category) {
        String sql = """
                SELECT n.business_id, n.business_name, n.zone_name, n.same_zone,
                       n.zone_avg_delivery_time, r.avg_rating, r.ratings_count
                FROM dbo.Nearby_Businesses_By_Category(?, ?) n
                LEFT JOIN dbo.BusinessRatingsSummary r ON r.business_id = n.business_id
                ORDER BY n.same_zone DESC, n.zone_avg_delivery_time, n.business_id
                """;
        return jdbcTemplate.queryForList(sql, addressId, category);
    }

    public Map<String, Object> getBusinessDetails(int businessId) {
        String sql = """
                SELECT d.business_id, d.business_name, d.description, d.link_website,
                       d.zone_name, d.opening_hour, d.closing_hour, d.is_open_now,
                       d.expected_delivery_time, d.status,
                       r.avg_rating, r.ratings_count
                FROM dbo.h_BusinessDetails(?) d
                LEFT JOIN dbo.BusinessRatingsSummary r ON r.business_id = d.business_id
                """;
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, businessId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Map<String, Object>> getBusinessProducts(int businessId) {
        return jdbcTemplate.queryForList(
                "SELECT * FROM dbo.h_BusinessProducts(?) ORDER BY product_id", businessId);
    }

    // ---------- 3.6 b) favorites and recommendations ----------

    public int toggleFavorite(int customerId, int itemId, String itemType) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Toggle_Favorite(?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, customerId);
                statement.setInt(3, itemId);
                statement.setString(4, itemType);
                statement.execute();
                return statement.getInt(1);
            }
        });
    }

    public List<Map<String, Object>> getFavoriteProducts(int customerId) {
        return jdbcTemplate.queryForList(
                "SELECT * FROM dbo.My_Favorites(?) ORDER BY product_name", customerId);
    }

    public List<Map<String, Object>> getFavoriteBusinesses(int customerId) {
        return jdbcTemplate.queryForList(
                "SELECT * FROM dbo.h_MyFavoriteBusinesses(?) ORDER BY business_name", customerId);
    }

    public List<Map<String, Object>> getRecommendedProducts(int customerId) {
        // no ORDER BY on purpose: the function already ranks them (TOP 10)
        return jdbcTemplate.queryForList("SELECT * FROM dbo.Recommended_Products(?)", customerId);
    }

    // ---------- 3.6 c) my orders ----------

    public List<Map<String, Object>> getOrderHistory(int customerId) {
        return jdbcTemplate.queryForList(
                "SELECT * FROM dbo.My_Order_History(?) ORDER BY order_date DESC, order_id DESC", customerId);
    }

    public Map<String, Object> getOrder(int customerId, int orderId) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT * FROM dbo.My_Order_History(?) WHERE order_id = ?", customerId, orderId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public List<Map<String, Object>> getSubOrders(int orderId) {
        return jdbcTemplate.queryForList(
                "SELECT * FROM dbo.h_OrderSubOrders(?) ORDER BY suborder_id", orderId);
    }

    public BigDecimal getZoneAverageTrackingTime(String zoneName) {
        List<BigDecimal> values = jdbcTemplate.queryForList(
                "SELECT avg_tracking_time FROM dbo.ZoneDeliveryPerformance WHERE zone_name = ?",
                BigDecimal.class, zoneName);
        return values.isEmpty() ? null : values.get(0);
    }

    public boolean subOrderBelongsToOrder(int orderId, int suborderId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM dbo.h_OrderSubOrders(?) WHERE suborder_id = ?",
                Integer.class, orderId, suborderId);
        return count != null && count > 0;
    }

    // ---------- 3.6 d) cancel and reorder ----------

    public int cancelOrder(int orderId) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Cancel_Order(?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, orderId);
                statement.execute();
                return statement.getInt(1);
            }
        });
    }

    public int reorder(int orderId, int addressId) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Reorder(?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, orderId);
                statement.setInt(3, addressId);
                statement.execute();
                return statement.getInt(1);
            }
        });
    }

    // ---------- 3.6 e) feedback and rider rating ----------

    public int submitFeedback(int suborderId, String headline, String description, int rating) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Submit_Feedback(?, ?, ?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, suborderId);
                statement.setString(3, headline);
                if (description == null || description.isBlank()) {
                    statement.setNull(4, Types.VARCHAR);
                } else {
                    statement.setString(4, description);
                }
                statement.setInt(5, rating);
                statement.execute();
                return statement.getInt(1);
            }
        });
    }

    public int rateRider(int suborderId, int riderRating) {
        return jdbcTemplate.execute((ConnectionCallback<Integer>) connection -> {
            try (CallableStatement statement = connection.prepareCall("{? = call Rate_Rider(?, ?)}")) {
                statement.registerOutParameter(1, Types.INTEGER);
                statement.setInt(2, suborderId);
                statement.setInt(3, riderRating);
                statement.execute();
                return statement.getInt(1);
            }
        });
    }
}
