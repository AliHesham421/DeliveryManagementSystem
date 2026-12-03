package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.dto.FeedbackDTO;
import com.ali.deliverymanagementsystem.dto.RateRiderDTO;
import com.ali.deliverymanagementsystem.dto.ReorderDTO;
import com.ali.deliverymanagementsystem.dto.ToggleFavoriteDTO;
import com.ali.deliverymanagementsystem.service.CustomerOrdersService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

// Member 5 (Layla Elfadali 64-7029): browsing, favorites, orders and feedback - section 3.6
@RestController
@RequestMapping("/api/customers/{customerId}")
public class CustomerOrdersController {

    private final CustomerOrdersService service;

    public CustomerOrdersController(CustomerOrdersService service) {
        this.service = service;
    }

    // ===================== 3.6 a) search and browse =====================

    @GetMapping("/search")
    public ResponseEntity<?> search(@PathVariable Integer customerId,
                                    @RequestParam(required = false) String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return failure("Type part of a business name to search.", -1);
        }
        if (keyword.trim().length() > 100) {
            return failure("Your search is too long. Use at most 100 characters.", -1);
        }
        return ResponseEntity.ok(service.searchBusinesses(customerId, keyword));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> categories(@PathVariable Integer customerId) {
        return ResponseEntity.ok(service.getCategories());
    }

    @GetMapping("/browse")
    public ResponseEntity<?> browse(@PathVariable Integer customerId,
                                    @RequestParam(required = false) String category) {
        if (category == null || category.isBlank()) {
            return failure("Choose a category first.", -1);
        }
        Integer addressId = service.getActiveAddressId(customerId);
        if (addressId == null) {
            return failure("You don't have an active address yet. Add an address first, then browse again.", -1);
        }
        return ResponseEntity.ok(service.browseByCategory(addressId, category));
    }

    @GetMapping("/businesses/{businessId}")
    public ResponseEntity<?> businessPage(@PathVariable Integer customerId,
                                          @PathVariable Integer businessId) {
        Map<String, Object> page = service.getBusinessPage(customerId, businessId);
        if (page == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", "We couldn't find this business. Go back and pick it again from the list."
            ));
        }
        return ResponseEntity.ok(page);
    }

    // ===================== 3.6 b) favorites and recommendations =====================

    @PostMapping("/favorites")
    public ResponseEntity<Map<String, Object>> toggleFavorite(@PathVariable Integer customerId,
                                                              @RequestBody ToggleFavoriteDTO request) {
        String type = request.getItemType();
        if (request.getItemId() == null || type == null
                || !(type.equals("Business") || type.equals("Product"))) {
            return failure("Something is wrong with this item. Refresh the page and try again.", -1);
        }

        boolean wasFavorite = type.equals("Business")
                ? service.isFavoriteBusiness(customerId, request.getItemId())
                : service.isFavoriteProduct(customerId, request.getItemId());

        int result = service.toggleFavorite(customerId, request.getItemId(), type);

        if (result == 0) {
            String what = type.equals("Business") ? "This business" : "This product";
            String message = wasFavorite
                    ? what + " was removed from your favorites."
                    : what + " was added to your favorites.";
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", message,
                    "isFavorite", !wasFavorite
            ));
        }

        String message = switch (result) {
            case -1 -> "We couldn't find this item anymore. Refresh the page and try again.";
            case -3 -> "Only a signed-in customer can keep favorites. Log in again and retry.";
            default -> "Your favorites could not be updated. Please try again.";
        };
        return failure(message, result);
    }

    @GetMapping("/favorites")
    public ResponseEntity<List<Map<String, Object>>> favoriteProducts(@PathVariable Integer customerId) {
        return ResponseEntity.ok(service.getFavoriteProducts(customerId));
    }

    @GetMapping("/favorite-businesses")
    public ResponseEntity<List<Map<String, Object>>> favoriteBusinesses(@PathVariable Integer customerId) {
        return ResponseEntity.ok(service.getFavoriteBusinesses(customerId));
    }

    @GetMapping("/recommendations")
    public ResponseEntity<List<Map<String, Object>>> recommendations(@PathVariable Integer customerId) {
        return ResponseEntity.ok(service.getRecommendedProducts(customerId));
    }

    // ===================== 3.6 c) my orders =====================

    @GetMapping("/orders")
    public ResponseEntity<List<Map<String, Object>>> orders(@PathVariable Integer customerId) {
        return ResponseEntity.ok(service.getOrderHistory(customerId));
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> orderDetails(@PathVariable Integer customerId,
                                          @PathVariable Integer orderId) {
        Map<String, Object> details = service.getOrderDetails(customerId, orderId);
        if (details == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false,
                    "message", "This order was not found in your orders."
            ));
        }
        return ResponseEntity.ok(details);
    }

    // ===================== 3.6 d) cancel and reorder =====================

    @PostMapping("/orders/{orderId}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(@PathVariable Integer customerId,
                                                           @PathVariable Integer orderId) {
        // Cancel_Order only takes an order id, so we make sure the order is really this customer's.
        Map<String, Object> order = service.getOrderRaw(customerId, orderId);
        if (order == null) {
            return failure("You can only cancel your own orders.", -3);
        }
        BigDecimal refund = service.refundableAmount(order).setScale(2, RoundingMode.HALF_UP);
        String method = (String) order.get("payment_method");

        int result = service.cancelOrder(orderId);

        if (result == 0) {
            String message = "Cash".equals(method)
                    ? "Order #" + orderId + " was cancelled. It was a cash order, so you don't have to pay anything."
                    : "Order #" + orderId + " was cancelled and " + refund + " EGP was refunded to your wallet.";
            return success(message);
        }

        String message = switch (result) {
            case -1 -> "We couldn't find this order. Refresh the page and try again.";
            case -4 -> "This order can't be cancelled because it is already cancelled or part of it was already picked up.";
            default -> "The order could not be cancelled. Please try again.";
        };
        return failure(message, result);
    }

    @PostMapping("/orders/{orderId}/reorder")
    public ResponseEntity<Map<String, Object>> reorder(@PathVariable Integer customerId,
                                                       @PathVariable Integer orderId,
                                                       @RequestBody ReorderDTO request) {
        if (request.getAddressId() == null) {
            return failure("Choose the address you want this order delivered to.", -1);
        }
        Map<String, Object> order = service.getOrderRaw(customerId, orderId);
        if (order == null) {
            return failure("You can only reorder your own orders.", -3);
        }

        int result = service.reorder(orderId, request.getAddressId());

        if (result == 0) {
            return success("Done! The products you can still order were copied into a new cart, "
                    + "and that address is now your active address. Open your cart to check out.");
        }

        String message = switch (result) {
            case -1 -> "We couldn't find this order. Refresh the page and try again.";
            case -2 -> "This address already has an open cart. Check out or empty that cart first, or choose another address.";
            case -3 -> "You can't reorder to this address. Either it isn't one of your addresses or your account is blacklisted (contact support).";
            case -5 -> "This address is in a different zone from the original order. Choose an address in " + order.get("zone_name") + ".";
            case -9 -> "None of the products in this order can be ordered right now, so there is nothing to copy.";
            default -> "The order could not be repeated. Please try again.";
        };
        return failure(message, result);
    }

    // ===================== 3.6 e) feedback and rider rating =====================

    @PostMapping("/orders/{orderId}/suborders/{suborderId}/feedback")
    public ResponseEntity<Map<String, Object>> submitFeedback(@PathVariable Integer customerId,
                                                              @PathVariable Integer orderId,
                                                              @PathVariable Integer suborderId,
                                                              @RequestBody FeedbackDTO request) {
        String headline = request.getHeadline() == null ? "" : request.getHeadline().trim();
        String description = request.getDescription() == null ? null : request.getDescription().trim();
        Integer rating = request.getRating();

        if (headline.isEmpty() || headline.length() > 100) {
            return failure("Write a headline (up to 100 characters).", -1);
        }
        if (description != null && description.length() > 500) {
            return failure("Your comment is too long. Keep it under 500 characters.", -1);
        }
        if (rating == null || rating < 1 || rating > 5) {
            return failure("Choose a rating from 1 to 5 stars.", -1);
        }
        if (!ownsSubOrder(customerId, orderId, suborderId)) {
            return failure("You can only give feedback on your own orders.", -3);
        }

        int result = service.submitFeedback(suborderId, headline, description, rating);

        if (result == 0) {
            return success("Thank you! Your feedback was saved.");
        }
        String message = switch (result) {
            case -1 -> "Write a headline and choose a rating from 1 to 5, then try again.";
            case -2 -> "You already left feedback for this part of the order.";
            case -4 -> "You can leave feedback only after this part of the order is delivered.";
            default -> "Your feedback could not be saved. Please try again.";
        };
        return failure(message, result);
    }

    @PostMapping("/orders/{orderId}/suborders/{suborderId}/rate-rider")
    public ResponseEntity<Map<String, Object>> rateRider(@PathVariable Integer customerId,
                                                         @PathVariable Integer orderId,
                                                         @PathVariable Integer suborderId,
                                                         @RequestBody RateRiderDTO request) {
        Integer rating = request.getRating();
        if (rating == null || rating < 1 || rating > 5) {
            return failure("Choose a rating from 1 to 5 stars for the rider.", -1);
        }
        if (!ownsSubOrder(customerId, orderId, suborderId)) {
            return failure("You can only rate riders of your own orders.", -3);
        }

        int result = service.rateRider(suborderId, rating);

        if (result == 0) {
            return success("Thanks! You gave the rider " + rating + (rating == 1 ? " star." : " stars."));
        }
        String message = switch (result) {
            case -1 -> "Choose a rating from 1 to 5 stars, then try again.";
            case -2 -> "You already rated the rider of this part of the order.";
            case -4 -> "You can rate the rider only after this part of the order is delivered.";
            default -> "Your rating could not be saved. Please try again.";
        };
        return failure(message, result);
    }

    // ===================== helpers =====================

    private boolean ownsSubOrder(int customerId, int orderId, int suborderId) {
        return service.getOrderRaw(customerId, orderId) != null
                && service.subOrderBelongsToOrder(orderId, suborderId);
    }

    private ResponseEntity<Map<String, Object>> success(String message) {
        return ResponseEntity.ok(Map.of("success", true, "message", message));
    }

    private ResponseEntity<Map<String, Object>> failure(String message, int errorCode) {
        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", errorCode
        ));
    }
}
