package com.example.manage.entity;

import lombok.Data;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String role; // "ADMIN", "USER"
}
