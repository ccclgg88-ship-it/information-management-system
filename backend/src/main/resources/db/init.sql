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
    stock INT,
    low_stock_threshold INT DEFAULT 5
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS sales_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(30) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    total_amount DECIMAL(12, 2),
    remark TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name_snapshot VARCHAR(100),
    unit_price_snapshot DECIMAL(10, 2),
    quantity INT NOT NULL,
    subtotal DECIMAL(12, 2),
    FOREIGN KEY (order_id) REFERENCES sales_order(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS stock_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    change_type VARCHAR(20) NOT NULL,
    change_amount INT NOT NULL,
    stock_after INT NOT NULL,
    related_order_id BIGINT,
    operator VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed Data: Users
INSERT INTO user (username, password, role) SELECT 'admin', '123456', 'ADMIN' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'admin');
INSERT INTO user (username, password, role) SELECT 'user', '123456', 'USER' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'user');
INSERT INTO user (username, password, role) SELECT '张三', '123456', 'USER' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = '张三');
INSERT INTO user (username, password, role) SELECT '李四', '123456', 'ADMIN' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = '李四');
INSERT INTO user (username, password, role) SELECT '王五', '123456', 'USER' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = '王五');

-- Seed Data: Products (idempotent)
INSERT INTO product (name, description, price, stock, low_stock_threshold) SELECT '笔记本电脑', '高性能商务笔记本', 5999.00, 20, 5 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '笔记本电脑');
INSERT INTO product (name, description, price, stock, low_stock_threshold) SELECT '无线鼠标', '人体工学无线鼠标', 129.00, 50, 5 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '无线鼠标');
INSERT INTO product (name, description, price, stock, low_stock_threshold) SELECT '机械键盘', '青轴机械键盘', 399.00, 30, 5 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '机械键盘');
INSERT INTO product (name, description, price, stock, low_stock_threshold) SELECT '显示器', '27寸4K显示器', 2199.00, 15, 5 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '显示器');
INSERT INTO product (name, description, price, stock, low_stock_threshold) SELECT '耳机', '降噪蓝牙耳机', 699.00, 8, 5 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = '耳机');

-- Patch existing products that may lack low_stock_threshold column data
UPDATE product SET low_stock_threshold = 5 WHERE low_stock_threshold IS NULL;

-- Seed Data: Orders (idempotent by order_no)
INSERT INTO sales_order (order_no, customer_name, status, total_amount, remark, created_at, updated_at) SELECT 'SO20260501100000001', '张三', 'PENDING', 6128.00, '急需发货', '2026-05-01 10:00:00', '2026-05-01 10:00:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sales_order WHERE order_no = 'SO20260501100000001');
INSERT INTO sales_order (order_no, customer_name, status, total_amount, remark, created_at, updated_at) SELECT 'SO20260502110000002', '李四', 'PAID', 2598.00, '已付款待发货', '2026-05-02 11:00:00', '2026-05-02 11:00:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sales_order WHERE order_no = 'SO20260502110000002');
INSERT INTO sales_order (order_no, customer_name, status, total_amount, remark, created_at, updated_at) SELECT 'SO20260503120000003', '王五', 'COMPLETED', 528.00, '订单完成', '2026-05-03 12:00:00', '2026-05-03 12:00:00' FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sales_order WHERE order_no = 'SO20260503120000003');

-- Seed Data: Order Items for PENDING order (order_id=1, 1台笔记本+1个鼠标)
INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal) SELECT 1, 1, '笔记本电脑', 5999.00, 1, 5999.00 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = 1 AND product_id = 1);
INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal) SELECT 1, 2, '无线鼠标', 129.00, 1, 129.00 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = 1 AND product_id = 2);

-- Seed Data: Order Items for PAID order (order_id=2, 1台显示器)
INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal) SELECT 2, 4, '显示器', 2199.00, 1, 2199.00 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = 2 AND product_id = 4);
INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal) SELECT 2, 5, '耳机', 699.00, 1, 399.00 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = 2 AND product_id = 5);

-- Seed Data: Order Items for COMPLETED order (order_id=3, 1个键盘+1个鼠标)
INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal) SELECT 3, 3, '机械键盘', 399.00, 1, 399.00 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = 3 AND product_id = 3);
INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal) SELECT 3, 2, '无线鼠标', 129.00, 1, 129.00 FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = 3 AND product_id = 2);
