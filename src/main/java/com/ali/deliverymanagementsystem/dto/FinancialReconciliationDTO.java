package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class FinancialReconciliationDTO {

    private int orderId;
    private BigDecimal expectedTotal;
    private BigDecimal orderTotal;
    private BigDecimal paymentAmount;
}