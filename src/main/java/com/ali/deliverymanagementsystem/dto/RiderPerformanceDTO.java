package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RiderPerformanceDTO {

    private int riderId;
    private String riderName;
    private String zoneName;
    private int completedDeliveries;
    private BigDecimal avgRating;
}