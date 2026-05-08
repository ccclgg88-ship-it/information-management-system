package com.example.manage.mapper;

import com.example.manage.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    User findByUsername(String username);
    void insert(User user);
    
    // Employee Management CRUD
    java.util.List<User> findAll();
    User findById(Long id);
    java.util.List<User> searchByKeyword(String keyword);
    void update(User user);
    void deleteById(Long id);
}
