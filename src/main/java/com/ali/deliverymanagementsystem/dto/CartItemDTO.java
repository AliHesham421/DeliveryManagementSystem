package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemDTO {

    private Integer productId;
    private String productName;
    private Integer businessId;
    private String businessName;
    private Integer quantity;
    private String notes;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;
    private Boolean isAvailable;
}