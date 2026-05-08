package com.example.manage.service;

import com.example.manage.entity.Product;
import com.example.manage.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Service
public class ProductService {
    @Autowired
    private ProductMapper productMapper;

    public List<Product> findAll() {
        return productMapper.findAll();
    }

    public Product findById(Long id) {
        return productMapper.findById(id);
    }
    
    public List<Product> searchByKeyword(String keyword) {
        return productMapper.searchByKeyword(keyword);
    }

    public void create(Product product) {
        productMapper.insert(product);
    }

    public void update(Product product) {
        productMapper.update(product);
    }

    public void delete(Long id) {
        productMapper.deleteById(id);
    }
}
