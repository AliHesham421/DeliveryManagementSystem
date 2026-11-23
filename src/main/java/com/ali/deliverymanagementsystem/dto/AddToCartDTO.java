package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddToCartDTO {

    private Integer productId;
    private Integer quantity;
    private String notes;
}