package com.example.manage.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StockLog {
    private Long id;
    private Long productId;
    private String changeType;
    private Integer changeAmount;
    private Integer stockAfter;
    private Long relatedOrderId;
    private String operator;
    private LocalDateTime createdAt;
}
