package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BusinessSalesDTO {

    private int productId;
    private String productName;
    private int unitsSold;
    private BigDecimal revenuePerProduct;
}