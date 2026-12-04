package com.ali.deliverymanagementsystem.dto;

import lombok.Data;

@Data
public class TopRiderDTO {

    private int riderRank;
    private int riderId;
    private String riderName;
    private int completedDeliveryCount;
}