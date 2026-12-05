package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CheckoutDTO {

    private Integer voucherId;
    private String paymentMethod;
    private Integer cardId;
    private BigDecimal expectedTotal;
}
