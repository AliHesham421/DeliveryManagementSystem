package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerProfileDTO {

    private Integer customerId;
    private String customerName;
    private String accountStatus;
    private BigDecimal walletBalance;
    private Integer activeAddressId;
    private String activeAddress;
    private Integer activeZoneId;
    private String activeZone;
}