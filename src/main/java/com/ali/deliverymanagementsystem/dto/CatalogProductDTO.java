package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CatalogProductDTO {
    private Integer productId;
    private String productName;
    private String description;
    private String category;
    private BigDecimal price;
    private BigDecimal discountAmount;
    private BigDecimal finalPrice;
    private Integer businessId;
    private String businessName;
    private Integer zoneId;
    private String zoneName;
}
