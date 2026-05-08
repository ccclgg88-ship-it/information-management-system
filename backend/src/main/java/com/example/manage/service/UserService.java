package com.example.manage.service;

import com.example.manage.entity.User;
import com.example.manage.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserMapper userMapper;

    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public void register(User user) {
        if (userMapper.findByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        // In real app, hash password here
        userMapper.insert(user);
    }
    
    // Employee Management Methods
    public List<User> findAll() {
        return userMapper.findAll();
    }
    
    public User findById(Long id) {
        return userMapper.findById(id);
    }
    
    public List<User> searchByKeyword(String keyword) {
        return userMapper.searchByKeyword(keyword);
    }
    
    public void update(User user) {
        // Validate password is provided
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new RuntimeException("修改员工信息时必须填写密码");
        }
        
        // Check if username is being changed to an existing one
        User existingUserWithUsername = userMapper.findByUsername(user.getUsername());
        if (existingUserWithUsername != null && !existingUserWithUsername.getId().equals(user.getId())) {
            throw new RuntimeException("用户名已存在");
        }
        
        userMapper.update(user);
    }
    
    public void delete(Long id) {
        // Prevent deletion of admin account
        User user = userMapper.findById(id);
        if (user != null && "admin".equals(user.getUsername())) {
            throw new RuntimeException("不允许删除admin账号");
        }
        userMapper.deleteById(id);
    }
}
