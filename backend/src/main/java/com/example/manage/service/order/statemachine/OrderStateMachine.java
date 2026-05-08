package com.example.manage.service.order.statemachine;

import com.example.manage.entity.SalesOrder;
import com.example.manage.entity.enums.OrderStatus;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Component
public class OrderStateMachine {
    
    private final Map<OrderStatus, Set<OrderStatus>> transitions = new HashMap<>();
    
    public OrderStateMachine() {
        Set<OrderStatus> pendingTransitions = new HashSet<>();
        pendingTransitions.add(OrderStatus.PAID);
        pendingTransitions.add(OrderStatus.CANCELLED);
        transitions.put(OrderStatus.PENDING, pendingTransitions);
        
        Set<OrderStatus> paidTransitions = new HashSet<>();
        paidTransitions.add(OrderStatus.SHIPPED);
        paidTransitions.add(OrderStatus.CANCELLED);
        transitions.put(OrderStatus.PAID, paidTransitions);
        
        Set<OrderStatus> shippedTransitions = new HashSet<>();
        shippedTransitions.add(OrderStatus.COMPLETED);
        shippedTransitions.add(OrderStatus.CANCELLED);
        transitions.put(OrderStatus.SHIPPED, shippedTransitions);
        
        transitions.put(OrderStatus.COMPLETED, new HashSet<>());
        transitions.put(OrderStatus.CANCELLED, new HashSet<>());
    }
    
    public boolean canTransit(OrderStatus from, OrderStatus to) {
        if (from == null || to == null) {
            return false;
        }
        Set<OrderStatus> allowed = transitions.get(from);
        return allowed != null && allowed.contains(to);
    }
    
    public void transit(SalesOrder order, OrderStatus to) {
        OrderStatus from = order.getStatus();
        if (!canTransit(from, to)) {
            throw new IllegalStateException("无法将订单从 " + from + " 转换为 " + to);
        }
        order.setStatus(to);
    }
    
    public OrderStatus getNextStatus(OrderStatus current) {
        if (current == OrderStatus.PENDING) return OrderStatus.PAID;
        if (current == OrderStatus.PAID) return OrderStatus.SHIPPED;
        if (current == OrderStatus.SHIPPED) return OrderStatus.COMPLETED;
        return null;
    }
    
    public boolean isTerminal(OrderStatus status) {
        return status == OrderStatus.COMPLETED || status == OrderStatus.CANCELLED;
    }
    
    public boolean canCancel(OrderStatus status) {
        return status == OrderStatus.PENDING || status == OrderStatus.PAID || status == OrderStatus.SHIPPED;
    }
    
    public boolean hasStockDeducted(OrderStatus status) {
        return status == OrderStatus.PENDING || status == OrderStatus.PAID || status == OrderStatus.SHIPPED;
    }
}
