package com.example.manage.controller;

import com.example.manage.common.ApiResponse;
import com.example.manage.entity.StockLog;
import com.example.manage.service.StockLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import java.util.List;

@RestController
@RequestMapping(value = "/api/stock-logs", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@CrossOrigin(origins = "*")
public class StockLogController {

    @Autowired
    private StockLogService stockLogService;

    @GetMapping
    public ApiResponse<List<StockLog>> list(
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String changeType) {
        return ApiResponse.success(stockLogService.findByCondition(productId, changeType));
    }
}
