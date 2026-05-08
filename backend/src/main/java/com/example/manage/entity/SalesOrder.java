package com.example.manage.entity;

import com.example.manage.entity.enums.OrderStatus;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SalesOrder {
    private Long id;
    private String orderNo;
    private String customerName;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
