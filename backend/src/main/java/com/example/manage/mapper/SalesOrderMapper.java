package com.example.manage.mapper;

import com.example.manage.entity.SalesOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface SalesOrderMapper {
    List<SalesOrder> findAll();

    List<SalesOrder> findByCondition(@Param("status") String status,
                                     @Param("orderNo") String orderNo,
                                     @Param("customerName") String customerName);

    SalesOrder findById(Long id);

    SalesOrder findByOrderNo(String orderNo);

    void insert(SalesOrder order);

    void update(SalesOrder order);

    void deleteById(Long id);
}
