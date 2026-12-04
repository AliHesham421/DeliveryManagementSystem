package com.ali.deliverymanagementsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class Governance {
    private Governance() {}

    public record Pending(int businessId, String businessName, String businessType, String zoneName, String partnerName) {}
    public record Business(int businessId, String businessName, String businessType, String zoneName, String partnerName,
                           String status, String openingHour, String closingHour, String suspensionReason) {}
    public record Zone(int zoneId, String zoneName) {}
    public record ZoneAdmin(int adminId, String adminName, String username, String zoneName) {}
    public record Customer(int customerId, String customerName, String username) {}
    public record Voucher(int voucherId, String promoCode, String customerName, boolean percentage, BigDecimal amount, LocalDate expiryDate) {}
    public record Entry(int customerId, String customerName, String reason, String blacklistedBy, boolean canLift) {}
    public record AdminForm(String firstName, String middleName, String lastName, String username, String password,
                            String email, String phone, LocalDate dob, String role, Integer zoneId) {}
    public record VoucherForm(Integer customerId, String promoCode, Boolean percentage, BigDecimal amount, LocalDate expiryDate) {}
    public record BlacklistForm(Integer customerId, String reason) {}
    public record Reason(String reason) {}
    public record Assignment(Integer zoneId) {}
}
