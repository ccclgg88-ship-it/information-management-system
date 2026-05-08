SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS manage_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE manage_db;

CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) DEFAULT 'USER'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2),
    stock INT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed Data
INSERT INTO user (username, password, role) VALUES ('admin', '123456', 'ADMIN');
INSERT INTO user (username, password, role) VALUES ('user', '123456', 'USER');
INSERT INTO user (username, password, role) VALUES ('张三', '123456', 'USER');
INSERT INTO user (username, password, role) VALUES ('李四', '123456', 'ADMIN');
INSERT INTO user (username, password, role) VALUES ('王五', '123456', 'USER');
