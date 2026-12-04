package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class TopSellingProductDTO {

    private int productId;
    private String productName;
    private String businessName;
    private String businessType;
    private int unitsSold;
    private BigDecimal totalRevenue;
}