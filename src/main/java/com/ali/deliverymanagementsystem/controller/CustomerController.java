package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.dto.*;
import com.ali.deliverymanagementsystem.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerCustomer(
            @RequestBody CustomerRegisterDTO request) {

        int result = customerService.registerCustomer(request);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Customer registered successfully."
            ));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Registration failed.",
                "errorCode", result
        ));
    }

    @GetMapping("/{customerId}/profile")
    public ResponseEntity<CustomerProfileDTO> getCustomerProfile(
            @PathVariable Integer customerId) {

        CustomerProfileDTO profile =
                customerService.getCustomerProfile(customerId);

        return ResponseEntity.ok(profile);
    }

    @GetMapping("/{customerId}/addresses")
    public ResponseEntity<List<CustomerAddressDTO>> getCustomerAddresses(
            @PathVariable Integer customerId) {

        List<CustomerAddressDTO> addresses =
                customerService.getCustomerAddresses(customerId);

        return ResponseEntity.ok(addresses);
    }

    @PostMapping("/{customerId}/addresses")
    public ResponseEntity<Map<String, Object>> addCustomerAddress(
            @PathVariable Integer customerId,
            @RequestBody AddAddressDTO request) {

        int result = customerService.addCustomerAddress(customerId, request);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Address added successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Invalid address description or zone ID.";
            case -3 -> "Customer does not exist.";
            default -> "Failed to add address.";
        };

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @PutMapping("/{customerId}/addresses/{addressId}/active")
    public ResponseEntity<Map<String, Object>> changeActiveAddress(
            @PathVariable Integer customerId,
            @PathVariable Integer addressId) {

        int result = customerService.changeActiveAddress(customerId, addressId);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Active address changed successfully."
            ));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Customer or address does not exist, or the address does not belong to this customer.",
                "errorCode", result
        ));
    }

    @PutMapping("/{customerId}/addresses/{addressId}")
    public ResponseEntity<Map<String, Object>> updateDeleteAddress(
            @PathVariable Integer customerId,
            @PathVariable Integer addressId,
            @RequestBody UpdateDeleteAddressDTO request) {

        int result = customerService.updateDeleteAddress(
                customerId, addressId, request);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Address operation completed successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Invalid action, address, or update details.";
            case -3 -> "This address does not belong to this customer.";
            case -4 -> "This address is currently being used by a cart or active order.";
            default -> "Address operation failed.";
        };

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @PostMapping("/{customerId}/cards")
    public ResponseEntity<Map<String, Object>> addCard(
            @PathVariable Integer customerId,
            @RequestBody AddCardDTO request) {

        int result = customerService.addCard(customerId, request);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Card added successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Invalid card information or expired card.";
            case -2 -> "This card already exists.";
            case -3 -> "Customer does not exist.";
            default -> "Failed to add card.";
        };

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @GetMapping("/{customerId}/cards")
    public ResponseEntity<List<CustomerCardDTO>> getCustomerCards(
            @PathVariable Integer customerId) {

        return ResponseEntity.ok(
                customerService.getCustomerCards(customerId)
        );
    }

    @PostMapping("/{customerId}/cart")
    public ResponseEntity<Map<String, Object>> createCart(
            @PathVariable Integer customerId) {

        int result = customerService.createCart(customerId);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Cart created successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Customer has no active address.";
            case -2 -> "An active cart already exists.";
            case -3 -> "Customer does not exist or is blacklisted.";
            default -> "Failed to create cart.";
        };

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @GetMapping("/{customerId}/cart")
    public ResponseEntity<Map<String, Object>> getActiveCart(
            @PathVariable Integer customerId) {

        Integer cartId = customerService.getActiveCart(customerId);

        if (cartId == null) {
            return ResponseEntity.ok(Map.of(
                    "success", false,
                    "message", "No active cart found."
            ));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "cartId", cartId
        ));
    }

    @PostMapping("/cart/{cartId}/items")
    public ResponseEntity<Map<String, Object>> addToCart(
            @PathVariable Integer cartId,
            @RequestBody AddToCartDTO request) {

        int result = customerService.addToCart(cartId, request);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product added to cart successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Invalid cart, product, or quantity.";
            case -4 -> "Cart or product is not active, or the address is invalid.";
            case -5 -> "Product and delivery address belong to different zones.";
            case -6 -> "Maximum quantity of 10 exceeded.";
            default -> "Failed to add product to cart.";
        };

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @DeleteMapping("/cart/{cartId}/items/{productId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @PathVariable Integer cartId,
            @PathVariable Integer productId) {

        int result = customerService.removeFromCart(cartId, productId);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Product removed from cart successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Cart or product does not exist.";
            case -4 -> "Cart is not active or its address is no longer active.";
            default -> "Failed to remove product.";
        };

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @GetMapping("/cart/{cartId}/items")
    public ResponseEntity<List<CartItemDTO>> getCartItems(
            @PathVariable Integer cartId) {

        return ResponseEntity.ok(
                customerService.getCartItems(cartId)
        );
    }

    @GetMapping("/{customerId}/vouchers")
    public ResponseEntity<List<CustomerVoucherDTO>> getCustomerVouchers(
            @PathVariable Integer customerId) {

        return ResponseEntity.ok(
                customerService.getCustomerVouchers(customerId)
        );
    }

    @PostMapping("/vouchers/calculate")
    public ResponseEntity<Map<String, Object>> calculateVoucherDiscount(
            @RequestBody CalculateVoucherDTO request) {

        BigDecimal discount = customerService.calculateVoucherDiscount(request);

        if (discount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Invalid voucher or order subtotal."
            ));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "discount", discount
        ));
    }

    @PostMapping("/cart/{cartId}/checkout")
    public ResponseEntity<Map<String, Object>> checkoutCart(
            @PathVariable Integer cartId,
            @RequestBody CheckoutDTO request) {

        int result = customerService.checkoutCart(cartId, request);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Checkout completed successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Invalid customer, payment method, or voucher.";
            case -3 -> "Customer is blacklisted or voucher belongs to another customer.";
            case -4 -> "Cart, address, product, business, or voucher validation failed.";
            case -5 -> "Product and delivery address belong to different zones.";
            case -7 -> "Invalid payment card or insufficient wallet balance.";
            case -8 -> "No available rider.";
            case -9 -> "Your cart is empty.";
            default -> "Checkout failed.";
        };

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginCustomer(
            @RequestBody CustomerLoginDTO request) {

        int result = customerService.loginCustomer(request);

        if (result == 1) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Login successful."
            ));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Invalid username or password."
        ));
    }
}