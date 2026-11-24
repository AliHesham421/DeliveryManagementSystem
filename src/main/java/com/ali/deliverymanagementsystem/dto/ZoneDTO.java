package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ZoneDTO {
    private Integer zoneId;
    private String zoneName;
    private BigDecimal deliveryFee;
}
