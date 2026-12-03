package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ToggleFavoriteDTO {

    private Integer itemId;
    private String itemType; // "Business" or "Product"
}
