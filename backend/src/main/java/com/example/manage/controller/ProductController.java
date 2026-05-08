package com.example.manage.controller;

import com.example.manage.common.ApiResponse;
import com.example.manage.entity.Product;
import com.example.manage.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import java.util.List;

@RestController
@RequestMapping(value = "/api/products", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping
    public ApiResponse<List<Product>> getAll() {
        return ApiResponse.success(productService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<Product> getOne(@PathVariable Long id) {
        return ApiResponse.success(productService.findById(id));
    }

    @GetMapping("/search")
    public ApiResponse<List<Product>> search(@RequestParam String keyword) {
        return ApiResponse.success(productService.searchByKeyword(keyword));
    }

    @PostMapping
    public ApiResponse<String> create(@RequestBody Product product) {
        productService.create(product);
        return ApiResponse.success("创建成功");
    }

    @PutMapping
    public ApiResponse<String> update(@RequestBody Product product) {
        productService.update(product);
        return ApiResponse.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        productService.delete(id);
        return ApiResponse.success("删除成功");
    }
}
