package com.ali.deliverymanagementsystem.dto;

import lombok.Data;

@Data
public class BusinessesPerZoneDTO {

    private int zoneId;
    private String zoneName;
    private int businessCount;
}