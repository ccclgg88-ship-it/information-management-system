package com.example.manage.service;

import com.example.manage.entity.StockLog;
import com.example.manage.mapper.StockLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StockLogService {
    @Autowired
    private StockLogMapper stockLogMapper;
    
    public List<StockLog> findAll(Long productId, String changeType) {
        return stockLogMapper.findAll(productId, changeType);
    }
    
    public void create(StockLog log) {
        stockLogMapper.insert(log);
    }
}
