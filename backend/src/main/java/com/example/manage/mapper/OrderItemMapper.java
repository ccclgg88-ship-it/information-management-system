package com.example.manage.mapper;

import com.example.manage.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface OrderItemMapper {
    List<OrderItem> findByOrderId(Long orderId);
    
    void insert(OrderItem item);
    
    void deleteByOrderId(Long orderId);
}
