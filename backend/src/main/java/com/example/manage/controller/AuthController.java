package com.example.manage.controller;

import com.example.manage.common.ApiResponse;
import com.example.manage.controller.dto.AuthRequest;
import com.example.manage.entity.User;
import com.example.manage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@CrossOrigin(origins = "*") // Allow frontend
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ApiResponse<User> login(@Valid @RequestBody AuthRequest request) {
        User user = userService.login(request.getUsername(), request.getPassword());
        if (user != null) {
            return ApiResponse.success(user);
        }
        return ApiResponse.error(401, "用户名或密码错误");
    }

    @PostMapping("/register")
    public ApiResponse<String> register(@Valid @RequestBody AuthRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setRole("USER"); // Default role
        try {
            userService.register(user);
            return ApiResponse.success("注册成功");
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }
}
