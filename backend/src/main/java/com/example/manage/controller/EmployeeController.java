package com.example.manage.controller;

import com.example.manage.common.ApiResponse;
import com.example.manage.entity.User;
import com.example.manage.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import java.util.List;

@RestController
@RequestMapping(value = "/api/employees", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
@CrossOrigin(origins = "*")
public class EmployeeController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ApiResponse<List<User>> getAll() {
        return ApiResponse.success(userService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<User> getOne(@PathVariable Long id) {
        return ApiResponse.success(userService.findById(id));
    }

    @GetMapping("/search")
    public ApiResponse<List<User>> search(@RequestParam String keyword) {
        return ApiResponse.success(userService.searchByKeyword(keyword));
    }

    @PostMapping
    public ApiResponse<String> create(@RequestBody User user) {
        try {
            userService.register(user);
            return ApiResponse.success("员工创建成功");
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @PutMapping
    public ApiResponse<String> update(@RequestBody User user) {
        try {
            userService.update(user);
            return ApiResponse.success("员工更新成功");
        } catch (RuntimeException e) {
            return ApiResponse.error(400, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> delete(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.success("员工删除成功");
    }
}
