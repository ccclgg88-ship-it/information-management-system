package com.example.manage.service;

import com.example.manage.common.InsufficientStockException;
import com.example.manage.entity.OrderItem;
import com.example.manage.entity.Product;
import com.example.manage.entity.SalesOrder;
import com.example.manage.entity.StockLog;
import com.example.manage.entity.enums.OrderStatus;
import com.example.manage.entity.enums.StockChangeType;
import com.example.manage.mapper.OrderItemMapper;
import com.example.manage.mapper.ProductMapper;
import com.example.manage.mapper.SalesOrderMapper;
import com.example.manage.mapper.StockLogMapper;
import com.example.manage.service.order.statemachine.OrderStateMachine;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class OrderService {

    @Autowired
    private SalesOrderMapper salesOrderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private StockLogMapper stockLogMapper;

    private final OrderStateMachine stateMachine = new OrderStateMachine();

    public List<SalesOrder> findAll() {
        return salesOrderMapper.findAll();
    }

    public List<SalesOrder> findByCondition(String status, String orderNo, String customerName) {
        return salesOrderMapper.findByCondition(status, orderNo, customerName);
    }

    public SalesOrder findById(Long id) {
        return salesOrderMapper.findById(id);
    }

    public List<OrderItem> findOrderItems(Long orderId) {
        return orderItemMapper.findByOrderId(orderId);
    }

    @Transactional
    public SalesOrder createOrder(String customerName, String remark, List<OrderItemRequest> items) {
        List<InsufficientStockException.StockShortage> shortages = new ArrayList<>();
        List<Product> products = new ArrayList<>();

        for (OrderItemRequest req : items) {
            Product product = productMapper.findById(req.getProductId());
            if (product == null) {
                shortages.add(new InsufficientStockException.StockShortage(
                        req.getProductId(), "未知商品", req.getQuantity(), 0));
            } else if (product.getStock() < req.getQuantity()) {
                shortages.add(new InsufficientStockException.StockShortage(
                        product.getId(), product.getName(), req.getQuantity(), product.getStock()));
            }
            products.add(product);
        }

        if (!shortages.isEmpty()) {
            throw new InsufficientStockException(shortages);
        }

        String orderNo = generateOrderNo();

        SalesOrder order = new SalesOrder();
        order.setOrderNo(orderNo);
        order.setCustomerName(customerName);
        order.setStatus(OrderStatus.PENDING.name());
        order.setRemark(remark);
        order.setTotalAmount(BigDecimal.ZERO);
        salesOrderMapper.insert(order);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            OrderItemRequest req = items.get(i);
            Product product = products.get(i);

            int rows = productMapper.deductStock(product.getId(), req.getQuantity());
            if (rows == 0) {
                throw new InsufficientStockException(List.of(
                        new InsufficientStockException.StockShortage(
                                product.getId(), product.getName(), req.getQuantity(), product.getStock())));
            }

            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(req.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(product.getId());
            item.setProductNameSnapshot(product.getName());
            item.setUnitPriceSnapshot(unitPrice);
            item.setQuantity(req.getQuantity());
            item.setSubtotal(subtotal);
            orderItems.add(item);
            orderItemMapper.insert(item);

            Product updated = productMapper.findById(product.getId());
            StockLog stockLog = new StockLog();
            stockLog.setProductId(product.getId());
            stockLog.setChangeType(StockChangeType.ORDER_DEDUCT.name());
            stockLog.setChangeAmount(-req.getQuantity());
            stockLog.setStockAfter(updated.getStock());
            stockLog.setRelatedOrderId(order.getId());
            stockLog.setOperator(customerName);
            stockLogMapper.insert(stockLog);
        }

        order.setTotalAmount(totalAmount);
        salesOrderMapper.update(order);

        return order;
    }

    @Transactional
    public void updateStatus(Long id, String targetStatus) {
        SalesOrder order = salesOrderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        OrderStatus target = OrderStatus.valueOf(targetStatus);
        stateMachine.transit(order, target);
        salesOrderMapper.update(order);
    }

    @Transactional
    public void cancelOrder(Long id) {
        SalesOrder order = salesOrderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        OrderStatus current = OrderStatus.valueOf(order.getStatus());
        if (current == OrderStatus.COMPLETED || current == OrderStatus.CANCELLED) {
            throw new IllegalStateException("终态订单无法取消");
        }

        stateMachine.transit(order, OrderStatus.CANCELLED);
        salesOrderMapper.update(order);

        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        for (OrderItem item : items) {
            productMapper.addStock(item.getProductId(), item.getQuantity());

            Product updated = productMapper.findById(item.getProductId());
            StockLog stockLog = new StockLog();
            stockLog.setProductId(item.getProductId());
            stockLog.setChangeType(StockChangeType.CANCEL_REFUND.name());
            stockLog.setChangeAmount(item.getQuantity());
            stockLog.setStockAfter(updated.getStock());
            stockLog.setRelatedOrderId(id);
            stockLog.setOperator("SYSTEM");
            stockLogMapper.insert(stockLog);
        }
    }

    @Transactional
    public void deleteOrder(Long id) {
        SalesOrder order = salesOrderMapper.findById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        if (!OrderStatus.PENDING.name().equals(order.getStatus())) {
            throw new IllegalStateException("仅PENDING状态订单可删除");
        }
        orderItemMapper.findByOrderId(id).forEach(item -> orderItemMapper.deleteById(item.getId()));
        salesOrderMapper.deleteById(id);
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        Random random = new Random();
        int rand = 1000 + random.nextInt(9000);
        return "SO" + timestamp + rand;
    }

    public static class OrderItemRequest {
        private Long productId;
        private Integer quantity;

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
    }
}
