package com.example.manage.mapper;

import com.example.manage.entity.SalesOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SalesOrderMapper {
    List<SalesOrder> findAll(@Param("status") String status, 
                            @Param("orderNo") String orderNo, 
                            @Param("customerName") String customerName,
                            @Param("offset") int offset,
                            @Param("limit") int limit);
    
    int count(@Param("status") String status, 
              @Param("orderNo") String orderNo, 
              @Param("customerName") String customerName);
    
    SalesOrder findById(Long id);
    
    void insert(SalesOrder order);
    
    void updateStatus(@Param("id") Long id, @Param("status") String status);
    
    void deleteById(Long id);
}
