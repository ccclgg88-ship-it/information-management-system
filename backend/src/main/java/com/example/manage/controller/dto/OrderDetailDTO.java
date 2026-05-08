package com.example.manage.controller.dto;

import com.example.manage.entity.OrderItem;
import com.example.manage.entity.SalesOrder;
import lombok.Data;
import java.util.List;

@Data
public class OrderDetailDTO {
    private SalesOrder order;
    private List<OrderItem> items;
}
