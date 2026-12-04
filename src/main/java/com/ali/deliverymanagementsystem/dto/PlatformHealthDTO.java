package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class PlatformHealthDTO {

    private int activeBusinesses;
    private int availableRiders;
    private int ordersToday;
    private BigDecimal avgDeliveryTimeToday;
    private int lowRatingsToday;
}