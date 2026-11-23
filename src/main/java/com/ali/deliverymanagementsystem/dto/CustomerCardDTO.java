package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerCardDTO {

    private Integer cardId;
    private String cardHolderName;
    private String lastFourDigits;
    private LocalDate expirationDate;
}