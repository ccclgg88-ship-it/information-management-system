package com.example.manage.service;

import com.example.manage.common.InsufficientStockException;
import com.example.manage.controller.dto.CreateOrderRequest;
import com.example.manage.controller.dto.OrderDetailDTO;
import com.example.manage.controller.dto.PageResult;
import com.example.manage.entity.OrderItem;
import com.example.manage.entity.Product;
import com.example.manage.entity.SalesOrder;
import com.example.manage.entity.StockLog;
import com.example.manage.entity.enums.OrderStatus;
import com.example.manage.entity.enums.StockChangeType;
import com.example.manage.mapper.OrderItemMapper;
import com.example.manage.mapper.ProductMapper;
import com.example.manage.mapper.SalesOrderMapper;
import com.example.manage.service.order.statemachine.OrderStateMachine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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
    private StockLogService stockLogService;
    
    @Autowired
    private OrderStateMachine orderStateMachine;
    
    private final Random random = new Random();
    
    public PageResult<SalesOrder> findAll(String status, String orderNo, String customerName, int page, int size) {
        int offset = (page - 1) * size;
        List<SalesOrder> orders = salesOrderMapper.findAll(status, orderNo, customerName, offset, size);
        int total = salesOrderMapper.count(status, orderNo, customerName);
        return new PageResult<>(orders, total, page, size);
    }
    
    public OrderDetailDTO findById(Long id) {
        SalesOrder order = salesOrderMapper.findById(id);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        OrderDetailDTO dto = new OrderDetailDTO();
        dto.setOrder(order);
        dto.setItems(items);
        return dto;
    }
    
    @Transactional
    public SalesOrder create(CreateOrderRequest request) {
        List<CreateOrderRequest.OrderItemRequest> itemRequests = request.getItems();
        if (itemRequests == null || itemRequests.isEmpty()) {
            throw new IllegalStateException("订单至少需要一个商品");
        }
        
        List<InsufficientStockException.StockInsufficientInfo> insufficientList = new ArrayList<>();
        List<Product> products = new ArrayList<>();
        
        for (CreateOrderRequest.OrderItemRequest itemReq : itemRequests) {
            Product product = productMapper.findById(itemReq.getProductId());
            if (product == null) {
                throw new IllegalStateException("商品不存在: " + itemReq.getProductId());
            }
            if (product.getStock() == null || product.getStock() < itemReq.getQuantity()) {
                insufficientList.add(new InsufficientStockException.StockInsufficientInfo(
                    product.getId(),
                    product.getName(),
                    itemReq.getQuantity(),
                    product.getStock() == null ? 0 : product.getStock()
                ));
            }
            products.add(product);
        }
        
        if (!insufficientList.isEmpty()) {
            throw new InsufficientStockException(insufficientList);
        }
        
        SalesOrder order = new SalesOrder();
        order.setOrderNo(generateOrderNo());
        order.setCustomerName(request.getCustomerName());
        order.setStatus(OrderStatus.PENDING);
        order.setRemark(request.getRemark());
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        
        for (int i = 0; i < itemRequests.size(); i++) {
            CreateOrderRequest.OrderItemRequest itemReq = itemRequests.get(i);
            Product product = products.get(i);
            
            BigDecimal unitPrice = product.getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);
            
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductNameSnapshot(product.getName());
            orderItem.setUnitPriceSnapshot(unitPrice);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setSubtotal(subtotal);
            orderItems.add(orderItem);
        }
        
        order.setTotalAmount(totalAmount);
        salesOrderMapper.insert(order);
        
        for (int i = 0; i < orderItems.size(); i++) {
            OrderItem orderItem = orderItems.get(i);
            CreateOrderRequest.OrderItemRequest itemReq = itemRequests.get(i);
            Product product = products.get(i);
            
            orderItem.setOrderId(order.getId());
            orderItemMapper.insert(orderItem);
            
            int deductResult = productMapper.deductStock(product.getId(), itemReq.getQuantity());
            if (deductResult == 0) {
                throw new InsufficientStockException(List.of(
                    new InsufficientStockException.StockInsufficientInfo(
                        product.getId(),
                        product.getName(),
                        itemReq.getQuantity(),
                        product.getStock()
                    )
                ));
            }
            
            int stockAfter = product.getStock() - itemReq.getQuantity();
            StockLog log = new StockLog();
            log.setProductId(product.getId());
            log.setChangeType(StockChangeType.ORDER_DEDUCT);
            log.setChangeAmount(-itemReq.getQuantity());
            log.setStockAfter(stockAfter);
            log.setRelatedOrderId(order.getId());
            log.setOperator("system");
            stockLogService.create(log);
        }
        
        return order;
    }
    
    @Transactional
    public void updateStatus(Long id, String targetStatusStr) {
        SalesOrder order = salesOrderMapper.findById(id);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        
        OrderStatus targetStatus;
        try {
            targetStatus = OrderStatus.valueOf(targetStatusStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("无效的订单状态: " + targetStatusStr);
        }
        
        orderStateMachine.transit(order, targetStatus);
        salesOrderMapper.updateStatus(id, targetStatus.name());
    }
    
    @Transactional
    public void cancelOrder(Long id) {
        SalesOrder order = salesOrderMapper.findById(id);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        
        if (!orderStateMachine.canCancel(order.getStatus())) {
            throw new IllegalStateException("当前状态无法取消订单");
        }
        
        boolean stockDeducted = orderStateMachine.hasStockDeducted(order.getStatus());
        
        if (stockDeducted) {
            List<OrderItem> items = orderItemMapper.findByOrderId(id);
            for (OrderItem item : items) {
                Product product = productMapper.findById(item.getProductId());
                if (product == null) {
                    continue;
                }
                
                productMapper.addStock(item.getProductId(), item.getQuantity());
                
                int stockAfter = product.getStock() + item.getQuantity();
                StockLog log = new StockLog();
                log.setProductId(item.getProductId());
                log.setChangeType(StockChangeType.CANCEL_REFUND);
                log.setChangeAmount(item.getQuantity());
                log.setStockAfter(stockAfter);
                log.setRelatedOrderId(order.getId());
                log.setOperator("system");
                stockLogService.create(log);
            }
        }
        
        orderStateMachine.transit(order, OrderStatus.CANCELLED);
        salesOrderMapper.updateStatus(id, OrderStatus.CANCELLED.name());
    }
    
    @Transactional
    public void delete(Long id) {
        SalesOrder order = salesOrderMapper.findById(id);
        if (order == null) {
            throw new IllegalStateException("订单不存在");
        }
        
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("仅 PENDING 状态的订单可以删除");
        }
        
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        for (OrderItem item : items) {
            productMapper.addStock(item.getProductId(), item.getQuantity());
            
            Product product = productMapper.findById(item.getProductId());
            int stockAfter = product != null ? product.getStock() + item.getQuantity() : item.getQuantity();
            StockLog log = new StockLog();
            log.setProductId(item.getProductId());
            log.setChangeType(StockChangeType.CANCEL_REFUND);
            log.setChangeAmount(item.getQuantity());
            log.setStockAfter(stockAfter);
            log.setRelatedOrderId(order.getId());
            log.setOperator("system");
            stockLogService.create(log);
        }
        
        salesOrderMapper.deleteById(id);
    }
    
    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        int randomNum = 1000 + random.nextInt(9000);
        return "SO" + timestamp + randomNum;
    }
}
