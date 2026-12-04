package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateZoneDTO {

    private String zoneName;
    private BigDecimal deliveryFee;
}