package com.ali.deliverymanagementsystem.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class BusinessFeedbackDTO {

    private BigDecimal avgRating;
    private int numberOfFeedbacks;
    private int fiveStar;
    private int fourStar;
    private int threeStar;
    private int twoStar;
    private int oneStar;
}