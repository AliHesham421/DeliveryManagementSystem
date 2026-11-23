package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerVoucherDTO {

    private Integer voucherId;
    private String promoCode;
    private Boolean isPercentage;
    private BigDecimal amount;
    private LocalDate expiryDate;
}