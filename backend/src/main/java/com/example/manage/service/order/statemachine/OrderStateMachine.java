package com.example.manage.service.order.statemachine;

import com.example.manage.entity.SalesOrder;
import com.example.manage.entity.enums.OrderStatus;
import java.util.Map;
import java.util.Set;

public class OrderStateMachine {

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            OrderStatus.PENDING, Set.of(OrderStatus.PAID, OrderStatus.CANCELLED),
            OrderStatus.PAID, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED),
            OrderStatus.COMPLETED, Set.of(),
            OrderStatus.CANCELLED, Set.of()
    );

    public boolean canTransit(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowed = TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }

    public void transit(SalesOrder order, OrderStatus targetStatus) {
        OrderStatus current = OrderStatus.valueOf(order.getStatus());
        if (!canTransit(current, targetStatus)) {
            throw new IllegalStateException(
                    "订单状态不允许从 " + current.name() + " 变更为 " + targetStatus.name());
        }
        order.setStatus(targetStatus.name());
    }
}
