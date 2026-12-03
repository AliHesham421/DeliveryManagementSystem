package com.ali.deliverymanagementsystem.service;

import com.ali.deliverymanagementsystem.repository.CustomerOrdersRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomerOrdersService {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm");

    private final CustomerOrdersRepository repository;

    public CustomerOrdersService(CustomerOrdersRepository repository) {
        this.repository = repository;
    }

    // ---------- search and browse ----------

    public List<Map<String, Object>> searchBusinesses(int customerId, String keyword) {
        return tidy(repository.searchBusinesses(customerId, keyword.trim()));
    }

    public List<String> getCategories() {
        return repository.getCategories();
    }

    public Integer getActiveAddressId(int customerId) {
        return repository.getActiveAddressId(customerId);
    }

    public List<Map<String, Object>> browseByCategory(int addressId, String category) {
        return tidy(repository.browseByCategory(addressId, category));
    }

    // Everything the business page needs in one call.
    public Map<String, Object> getBusinessPage(int customerId, int businessId) {
        Map<String, Object> details = repository.getBusinessDetails(businessId);
        if (details == null) {
            return null;
        }

        List<Integer> favoriteProductIds = new ArrayList<>();
        for (Map<String, Object> favorite : repository.getFavoriteProducts(customerId)) {
            favoriteProductIds.add(((Number) favorite.get("product_id")).intValue());
        }

        Map<String, Object> page = new LinkedHashMap<>();
        page.put("details", tidy(details));
        page.put("products", tidy(repository.getBusinessProducts(businessId)));
        page.put("isFavorite", isFavoriteBusiness(customerId, businessId));
        page.put("favoriteProductIds", favoriteProductIds);
        return page;
    }

    // ---------- favorites and recommendations ----------

    public boolean isFavoriteBusiness(int customerId, int businessId) {
        for (Map<String, Object> business : repository.getFavoriteBusinesses(customerId)) {
            if (((Number) business.get("business_id")).intValue() == businessId) {
                return true;
            }
        }
        return false;
    }

    public boolean isFavoriteProduct(int customerId, int productId) {
        for (Map<String, Object> product : repository.getFavoriteProducts(customerId)) {
            if (((Number) product.get("product_id")).intValue() == productId) {
                return true;
            }
        }
        return false;
    }

    public int toggleFavorite(int customerId, int itemId, String itemType) {
        return repository.toggleFavorite(customerId, itemId, itemType);
    }

    public List<Map<String, Object>> getFavoriteProducts(int customerId) {
        return tidy(repository.getFavoriteProducts(customerId));
    }

    public List<Map<String, Object>> getFavoriteBusinesses(int customerId) {
        return tidy(repository.getFavoriteBusinesses(customerId));
    }

    public List<Map<String, Object>> getRecommendedProducts(int customerId) {
        return tidy(repository.getRecommendedProducts(customerId));
    }

    // ---------- orders ----------

    public List<Map<String, Object>> getOrderHistory(int customerId) {
        List<Map<String, Object>> orders = repository.getOrderHistory(customerId);
        for (Map<String, Object> order : orders) {
            order.put("refundable_amount", refundableAmount(order));
        }
        return tidy(orders);
    }

    // null means the order does not exist or belongs to someone else
    public Map<String, Object> getOrderRaw(int customerId, int orderId) {
        return repository.getOrder(customerId, orderId);
    }

    public boolean subOrderBelongsToOrder(int orderId, int suborderId) {
        return repository.subOrderBelongsToOrder(orderId, suborderId);
    }

    public Map<String, Object> getOrderDetails(int customerId, int orderId) {
        Map<String, Object> order = repository.getOrder(customerId, orderId);
        if (order == null) {
            return null;
        }
        order.put("refundable_amount", refundableAmount(order));

        BigDecimal zoneAverage = repository.getZoneAverageTrackingTime((String) order.get("zone_name"));
        LocalDateTime orderDate = toDateTime(order.get("order_date"));
        LocalDateTime now = LocalDateTime.now();

        List<Map<String, Object>> parts = repository.getSubOrders(orderId);
        for (Map<String, Object> part : parts) {
            addEstimatedArrival(part, zoneAverage, orderDate, now);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("order", tidy(order));
        result.put("suborders", tidy(parts));
        return result;
    }

    // ---------- cancel, reorder, feedback ----------

    public int cancelOrder(int orderId) {
        return repository.cancelOrder(orderId);
    }

    public int reorder(int orderId, int addressId) {
        return repository.reorder(orderId, addressId);
    }

    public int submitFeedback(int suborderId, String headline, String description, int rating) {
        return repository.submitFeedback(suborderId, headline, description, rating);
    }

    public int rateRider(int suborderId, int riderRating) {
        return repository.rateRider(suborderId, riderRating);
    }

    // What the customer would get back if the order were cancelled now.
    public BigDecimal refundableAmount(Map<String, Object> order) {
        BigDecimal total = (BigDecimal) order.get("total_amount");
        BigDecimal refunded = (BigDecimal) order.get("refunded_amount");
        if (total == null) {
            return BigDecimal.ZERO;
        }
        return refunded == null ? total : total.subtract(refunded);
    }

    /*
     * Estimated arrival of one part of the order. The database does not store an ETA,
     * so we predict one from what it already has:
     *  - not picked up yet: assigned time + the business's expected_delivery_time
     *  - picked up: pick-up time + the zone's real average delivery time
     *    (avg_tracking_time from ZoneDeliveryPerformance); if the zone has no history yet,
     *    we fall back to expected_delivery_time.
     */
    private void addEstimatedArrival(Map<String, Object> part, BigDecimal zoneAverage,
                                     LocalDateTime orderDate, LocalDateTime now) {
        String status = (String) part.get("status");
        if (!status.equals("Placed") && !status.equals("Assigned") && !status.equals("Picked Up")) {
            return; // delivered or cancelled: nothing to predict
        }

        int promisedMinutes = ((Number) part.get("expected_delivery_time")).intValue();
        LocalDateTime start;
        long minutes;
        String basedOn;

        if (status.equals("Picked Up") && part.get("picked_up_at") != null) {
            start = toDateTime(part.get("picked_up_at"));
            if (zoneAverage != null) {
                minutes = Math.round(zoneAverage.doubleValue());
                basedOn = "how long deliveries in your zone usually take after pick-up";
            } else {
                minutes = promisedMinutes;
                basedOn = "the business's expected delivery time";
            }
        } else {
            start = part.get("assigned_at") != null ? toDateTime(part.get("assigned_at")) : orderDate;
            minutes = promisedMinutes;
            basedOn = "the business's expected delivery time";
        }

        LocalDateTime eta = start.plusMinutes(minutes);
        long minutesLeft = Duration.between(now, eta).toMinutes();

        part.put("eta", eta.format(HOUR_MINUTE));
        part.put("minutes_left", Math.max(minutesLeft, 0));
        part.put("running_late", minutesLeft < 0);
        part.put("eta_based_on", basedOn);
    }

    private LocalDateTime toDateTime(Object value) {
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime;
        }
        return LocalDateTime.now();
    }

    // Dates and times come back from SQL Server as java.sql types.
    // We turn them into short readable text before sending them to React.
    private Map<String, Object> tidy(Map<String, Object> row) {
        Map<String, Object> clean = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            Object value = entry.getValue();
            if (value instanceof Timestamp timestamp) {
                value = timestamp.toLocalDateTime().format(DATE_TIME);
            } else if (value instanceof LocalDateTime dateTime) {
                value = dateTime.format(DATE_TIME);
            } else if (value instanceof Time time) {
                value = time.toLocalTime().format(HOUR_MINUTE);
            }
            clean.put(entry.getKey(), value);
        }
        return clean;
    }

    private List<Map<String, Object>> tidy(List<Map<String, Object>> rows) {
        List<Map<String, Object>> clean = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            clean.add(tidy(row));
        }
        return clean;
    }
}
