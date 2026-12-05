package com.ali.deliverymanagementsystem.dto;

import java.math.BigDecimal;

public record ZoneComparisonRow(int zoneId, String zoneName, int activeBusinesses, int businessesWithOrders,
                                int numberOfOrders, int deliveryCount, BigDecimal avgTrackingTime,
                                BigDecimal platformCommission) {}
