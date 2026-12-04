package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ZonePerformanceDTO {

    private int zoneId;
    private String zoneName;
    private int deliveryCount;
    private BigDecimal avgTrackingTime;
}