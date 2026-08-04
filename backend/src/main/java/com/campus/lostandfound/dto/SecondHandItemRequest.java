package com.campus.lostandfound.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SecondHandItemRequest {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String category;
    private String condition;
    private String tradeMode;
    private String location;
}
