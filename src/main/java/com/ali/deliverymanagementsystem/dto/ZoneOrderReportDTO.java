package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ZoneOrderReportDTO {

    private int zoneId;
    private String zoneName;
    private int numberOfOrders;
    private BigDecimal avgOrderTotal;
    private BigDecimal platformCommission;
}