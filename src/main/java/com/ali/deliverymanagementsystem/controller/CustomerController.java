package com.ali.deliverymanagementsystem.controller;

import com.ali.deliverymanagementsystem.dto.*;
import com.ali.deliverymanagementsystem.config.AccountSession;
import com.ali.deliverymanagementsystem.service.CustomerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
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

        if (request.getFirstName() == null || request.getFirstName().isBlank() || request.getFirstName().length() > 30
                || request.getMiddleName() != null && request.getMiddleName().length() > 30
                || request.getLastName() == null || request.getLastName().isBlank() || request.getLastName().length() > 30
                || request.getUsername() == null || request.getUsername().isBlank() || request.getUsername().length() > 30
                || request.getPassword() == null || request.getPassword().isBlank() || request.getPassword().length() > 30
                || request.getEmail() == null || request.getEmail().length() > 100 || !request.getEmail().matches("[^\\s@]+@[^\\s@]+")
                || request.getDob() != null && request.getDob().isAfter(LocalDate.now())
                || request.getPhone() == null || !request.getPhone().matches("\\d{11}")) {
            return ResponseEntity.badRequest().body(Map.of("success", false,
                    "message", "Check the required fields, maximum field lengths and 11-digit phone number."));
        }
        int result = customerService.registerCustomer(request);

        if (result == 0) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Customer registered successfully."
            ));
        }

        String message = switch (result) {
            case -1 -> "Please check your information. Required fields, phone number or date of birth are invalid.";
            case -2 -> "That username or email is already registered.";
            default -> "Registration failed. Please check your information and try again.";
        };
        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", message,
                "errorCode", result
        ));
    }

    @PutMapping("/{customerId}/password")
    public ResponseEntity<Map<String, Object>> changePassword(
            @PathVariable Integer customerId, @RequestBody ChangePasswordDTO request) {
        if (request.getOldPassword() == null || request.getOldPassword().isBlank()
                || request.getNewPassword() == null || request.getNewPassword().isBlank()
                || request.getNewPassword().length() > 30
                || request.getNewPasswordRepeat() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false, "message", "Enter your current password and a new password of up to 30 characters."));
        }
        int result = customerService.changePassword(customerId, request);
        if (result == 0) return ResponseEntity.ok(Map.of("success", true, "message", "Password changed successfully."));
        return ResponseEntity.badRequest().body(Map.of(
                "success", false, "message", "The current password is incorrect, the new passwords do not match, or the new password is unchanged."));
    }

    @GetMapping("/{customerId}/profile")
    public ResponseEntity<CustomerProfileDTO> getCustomerProfile(
            @PathVariable Integer customerId) {

        CustomerProfileDTO profile =
                customerService.getCustomerProfile(customerId);

        return ResponseEntity.ok(profile);
    }

    @GetMapping("/{customerId}/account")
    public ResponseEntity<CustomerAccountDTO> getCustomerAccount(@PathVariable Integer customerId) {
        return ResponseEntity.ok(customerService.getCustomerAccount(customerId));
    }

    @PutMapping("/{customerId}/profile")
    public ResponseEntity<Map<String, Object>> updateCustomerProfile(
            @PathVariable Integer customerId, @RequestBody UpdateCustomerProfileDTO request) {
        if (request.getFirstName() == null || request.getFirstName().isBlank() || request.getFirstName().length() > 30
                || request.getMiddleName() != null && request.getMiddleName().length() > 30
                || request.getLastName() == null || request.getLastName().isBlank() || request.getLastName().length() > 30
                || request.getEmail() == null || request.getEmail().length() > 100
                || !request.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                || request.getPhone() == null || !request.getPhone().matches("\\d{11}")
                || request.getDob() != null && request.getDob().isAfter(LocalDate.now())) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Check the name lengths, email, 11-digit phone number and date of birth."));
        }
        int result = customerService.updateCustomerProfile(customerId, request);
        if (result == 0) return ResponseEntity.ok(Map.of("success", true, "message", "Profile updated successfully."));
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", result == -2 ? "That email is already used by another account." : "Customer account was not found."));
    }

    @GetMapping("/catalog/products")
    public ResponseEntity<List<CatalogProductDTO>> getCatalogProducts() {
        return ResponseEntity.ok(customerService.getCatalogProducts());
    }

    @GetMapping("/catalog/zones")
    public ResponseEntity<List<ZoneDTO>> getZones() {
        return ResponseEntity.ok(customerService.getZones());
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

    @DeleteMapping("/{customerId}/cards/{cardId}")
    public ResponseEntity<Map<String, Object>> deleteCard(
            @PathVariable Integer customerId, @PathVariable Integer cardId) {
        int result = customerService.deleteCard(customerId, cardId);
        if (result == 0) return ResponseEntity.ok(Map.of("success", true, "message", "Card deleted successfully."));
        String message = result == -2 ? "This card is linked to a payment and cannot be deleted." : "Card was not found for this customer.";
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", message));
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

    @PutMapping("/{customerId}/cart/{cartId}/items/{productId}/quantity")
    public ResponseEntity<Map<String, Object>> updateCartQuantity(
            @PathVariable Integer customerId, @PathVariable Integer cartId,
            @PathVariable Integer productId, @RequestBody Map<String, Integer> request) {
        Integer quantity = request.get("quantity");
        if (quantity == null || quantity < 1 || quantity > 10) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Quantity must be between 1 and 10."));
        }
        int result = customerService.updateCartQuantity(customerId, cartId, productId, quantity);
        if (result == 0) return ResponseEntity.ok(Map.of("success", true, "message", "Cart quantity updated."));
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Cart item could not be updated. Check cart status, ownership, product availability and delivery zone."));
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

    @PostMapping("/{customerId}/vouchers/calculate")
    public ResponseEntity<Map<String, Object>> calculateVoucherDiscount(
            @PathVariable Integer customerId, @RequestBody CalculateVoucherDTO request) {

        BigDecimal discount = customerService.calculateVoucherDiscount(customerId, request);

        if (discount.compareTo(BigDecimal.ZERO) < 0) {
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

    @GetMapping("/cart/{cartId}/checkout/quote")
    public CheckoutQuote checkoutQuote(@PathVariable int cartId, @RequestParam(required = false) Integer voucherId) {
        return customerService.getCheckoutQuote(cartId, voucherId);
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

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logoutCustomer(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("success", true, "message", "Logged out successfully."));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> loginCustomer(
            @RequestBody CustomerLoginDTO request, HttpServletRequest servletRequest) {

        int result = customerService.loginCustomer(request);

        if (result == 1) {
            Integer customerId = customerService.getCustomerIdByUsername(request.getUsername());
            AccountSession.renew(servletRequest).setAttribute("customerId", customerId);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Login successful.",
                    "customerId", customerId
            ));
        }

        return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Invalid username or password."
        ));
    }
}
