package com.ali.deliverymanagementsystem.dto;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutQuote(List<BusinessCharge> businesses, BigDecimal subtotal, BigDecimal deliveryFees,
                            BigDecimal voucherDiscount, BigDecimal total) {
    public record BusinessCharge(int businessId, String businessName, BigDecimal subtotal, BigDecimal deliveryFee) {}
}
