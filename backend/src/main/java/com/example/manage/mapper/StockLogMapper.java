package com.example.manage.mapper;

import com.example.manage.entity.StockLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface StockLogMapper {
    List<StockLog> findByCondition(@Param("productId") Long productId,
                                   @Param("changeType") String changeType);

    void insert(StockLog stockLog);
}
