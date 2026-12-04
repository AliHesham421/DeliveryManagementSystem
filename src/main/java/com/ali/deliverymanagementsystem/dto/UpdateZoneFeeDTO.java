package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateZoneFeeDTO {

    private BigDecimal newFee;
}