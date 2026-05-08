package com.example.manage.controller.dto;

import com.example.manage.entity.OrderItem;
import com.example.manage.entity.SalesOrder;
import java.util.List;

public class OrderDetailDTO {
    private SalesOrder order;
    private List<OrderItem> items;

    public OrderDetailDTO(SalesOrder order, List<OrderItem> items) {
        this.order = order;
        this.items = items;
    }

    public SalesOrder getOrder() { return order; }
    public void setOrder(SalesOrder order) { this.order = order; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
