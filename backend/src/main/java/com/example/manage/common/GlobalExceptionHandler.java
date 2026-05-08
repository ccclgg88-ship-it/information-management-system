package com.example.manage.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.stream.Collectors;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ApiResponse<String> handleException(Exception e) {
        e.printStackTrace();
        return ApiResponse.error(500, e.getMessage());
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<String> handleValidationException(MethodArgumentNotValidException e) {
         String message = e.getBindingResult().getAllErrors().stream()
                .map(error -> error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return ApiResponse.error(400, message);
    }
    
    @ExceptionHandler(InsufficientStockException.class)
    public ApiResponse<List<Map<String, Object>>> handleInsufficientStockException(InsufficientStockException e) {
        List<Map<String, Object>> data = new ArrayList<>();
        for (InsufficientStockException.StockInsufficientInfo info : e.getStockInsufficientInfoList()) {
            Map<String, Object> item = new HashMap<>();
            item.put("productId", info.getProductId());
            item.put("productName", info.getProductName());
            item.put("requested", info.getRequested());
            item.put("available", info.getAvailable());
            data.add(item);
        }
        ApiResponse<List<Map<String, Object>>> response = new ApiResponse<>();
        response.setCode(409);
        response.setMessage(e.getMessage());
        response.setData(data);
        return response;
    }
    
    @ExceptionHandler(IllegalStateException.class)
    public ApiResponse<String> handleIllegalStateException(IllegalStateException e) {
        return ApiResponse.error(400, e.getMessage());
    }
}
