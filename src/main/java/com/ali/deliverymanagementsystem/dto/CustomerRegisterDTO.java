package com.ali.deliverymanagementsystem.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CustomerRegisterDTO {

    private String firstName;
    private String middleName;
    private String lastName;
    private String username;
    private String password;
    private String email;
    private String phone;
    private LocalDate dob;
}