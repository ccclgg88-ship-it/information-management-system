package com.example.manage.service;

import com.example.manage.entity.StockLog;
import com.example.manage.mapper.StockLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Service
public class StockLogService {

    @Autowired
    private StockLogMapper stockLogMapper;

    public List<StockLog> findByCondition(Long productId, String changeType) {
        return stockLogMapper.findByCondition(productId, changeType);
    }
}
