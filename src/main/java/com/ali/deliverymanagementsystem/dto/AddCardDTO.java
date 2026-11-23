package com.ali.deliverymanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddCardDTO {

    private String cardNo;
    private String cardHolderName;
    private LocalDate expirationDate;
}