package com.example.manage.mapper;

import com.example.manage.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ProductMapper {
    List<Product> findAll();
    Product findById(Long id);
    List<Product> searchByKeyword(String keyword);
    void insert(Product product);
    void update(Product product);
    void deleteById(Long id);
    int deductStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
    void addStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
