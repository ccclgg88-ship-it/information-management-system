package com.example.manage.controller;

import com.example.manage.common.ApiResponse;
import com.example.manage.controller.dto.CreateOrderRequest;
import com.example.manage.controller.dto.OrderDetailDTO;
import com.example.manage.controller.dto.UpdateOrderStatusRequest;
import com.example.manage.entity.OrderItem;
import com.example.manage.entity.SalesOrder;
import com.example.manage.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/api/orders", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ApiResponse<List<SalesOrder>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String customerName) {
        if (status != null || orderNo != null || customerName != null) {
            return ApiResponse.success(orderService.findByCondition(status, orderNo, customerName));
        }
        return ApiResponse.success(orderService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailDTO> detail(@PathVariable Long id) {
        SalesOrder order = orderService.findById(id);
        if (order == null) {
            return ApiResponse.error(404, "订单不存在");
        }
        List<OrderItem> items = orderService.findOrderItems(id);
        return ApiResponse.success(new OrderDetailDTO(order, items));
    }

    @PostMapping
    public ApiResponse<SalesOrder> create(@RequestBody CreateOrderRequest request) {
        List<OrderService.OrderItemRequest> itemRequests = request.getItems().stream()
                .map(input -> {
                    OrderService.OrderItemRequest req = new OrderService.OrderItemRequest();
                    req.setProductId(input.getProductId());
                    req.setQuantity(input.getQuantity());
                    return req;
                }).collect(Collectors.toList());
        SalesOrder order = orderService.createOrder(request.getCustomerName(), request.getRemark(), itemRequests);
        return ApiResponse.success(order);
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<String> updateStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusRequest request) {
        if ("CANCELLED".equals(request.getTargetStatus())) {
            orderService.cancelOrder(id);
        } else {
            orderService.updateStatus(id, request.getTargetStatus());
        }
        return ApiResponse.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ApiResponse.success("订单删除成功");
    }
}
