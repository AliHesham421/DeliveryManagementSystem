package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerAddressDTO {

    private Integer addressId;
    private String description;
    private Integer zoneId;
    private String zoneName;
    private Boolean isActive;
}