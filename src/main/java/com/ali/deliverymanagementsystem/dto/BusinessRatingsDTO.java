package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BusinessRatingsDTO {

    private int businessId;
    private String businessName;
    private BigDecimal avgRating;
    private int ratingsCount;
}