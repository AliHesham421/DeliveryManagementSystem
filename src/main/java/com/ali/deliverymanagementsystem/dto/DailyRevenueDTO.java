package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class DailyRevenueDTO {

    private String zoneName;
    private String businessType;
    private int numberOfSuborders;
    private BigDecimal grossSales;
    private BigDecimal deliveryFees;
    private BigDecimal platformCommission;
}