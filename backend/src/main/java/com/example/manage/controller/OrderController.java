package com.example.manage.controller;

import com.example.manage.common.ApiResponse;
import com.example.manage.controller.dto.CreateOrderRequest;
import com.example.manage.controller.dto.OrderDetailDTO;
import com.example.manage.controller.dto.PageResult;
import com.example.manage.controller.dto.UpdateOrderStatusRequest;
import com.example.manage.entity.SalesOrder;
import com.example.manage.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;

@RestController
@RequestMapping(value = "/api/orders", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ApiResponse<PageResult<SalesOrder>> getAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String customerName,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(orderService.findAll(status, orderNo, customerName, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailDTO> getOne(@PathVariable Long id) {
        return ApiResponse.success(orderService.findById(id));
    }

    @PostMapping
    public ApiResponse<SalesOrder> create(@RequestBody CreateOrderRequest request) {
        return ApiResponse.success(orderService.create(request));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<String> updateStatus(@PathVariable Long id, @RequestBody UpdateOrderStatusRequest request) {
        orderService.updateStatus(id, request.getTargetStatus());
        return ApiResponse.success("状态更新成功");
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<String> cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return ApiResponse.success("订单取消成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ApiResponse.success("删除成功");
    }
}
