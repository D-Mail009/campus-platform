package com.campus.lostandfound.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SecondHandTransactionRequest {
    private Long itemId;
    private BigDecimal price;
}
