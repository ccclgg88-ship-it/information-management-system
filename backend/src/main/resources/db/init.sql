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

DROP PROCEDURE IF EXISTS add_low_stock_threshold_if_missing;
DELIMITER //
CREATE PROCEDURE add_low_stock_threshold_if_missing()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'product'
          AND COLUMN_NAME = 'low_stock_threshold'
    ) THEN
        ALTER TABLE product ADD COLUMN low_stock_threshold INT DEFAULT 5;
    END IF;
END //
DELIMITER ;
CALL add_low_stock_threshold_if_missing();
DROP PROCEDURE IF EXISTS add_low_stock_threshold_if_missing;

CREATE TABLE IF NOT EXISTS sales_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    customer_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    total_amount DECIMAL(12, 2) NOT NULL DEFAULT 0,
    remark TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name_snapshot VARCHAR(100) NOT NULL,
    unit_price_snapshot DECIMAL(10, 2) NOT NULL,
    quantity INT NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id),
    FOREIGN KEY (order_id) REFERENCES sales_order(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS stock_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    change_type VARCHAR(30) NOT NULL,
    change_amount INT NOT NULL,
    stock_after INT NOT NULL,
    related_order_id BIGINT,
    operator VARCHAR(100) NOT NULL DEFAULT 'system',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_product_id (product_id),
    INDEX idx_change_type (change_type),
    FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO user (username, password, role) 
SELECT 'admin', '123456', 'ADMIN' 
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'admin');

INSERT INTO user (username, password, role) 
SELECT 'user', '123456', 'USER' 
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = 'user');

INSERT INTO user (username, password, role) 
SELECT '张三', '123456', 'USER' 
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = '张三');

INSERT INTO user (username, password, role) 
SELECT '李四', '123456', 'ADMIN' 
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = '李四');

INSERT INTO user (username, password, role) 
SELECT '王五', '123456', 'USER' 
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username = '王五');

INSERT INTO product (name, description, price, stock, low_stock_threshold) 
SELECT 'iPhone 15', 'Apple iPhone 15 128GB', 5999.00, 50, 10 
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'iPhone 15');

INSERT INTO product (name, description, price, stock, low_stock_threshold) 
SELECT 'MacBook Pro', 'Apple MacBook Pro 14-inch', 14999.00, 20, 5 
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'MacBook Pro');

INSERT INTO product (name, description, price, stock, low_stock_threshold) 
SELECT 'AirPods Pro', 'Apple AirPods Pro 2nd Gen', 1899.00, 3, 5 
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'AirPods Pro');

INSERT INTO product (name, description, price, stock, low_stock_threshold) 
SELECT 'iPad Air', 'Apple iPad Air 11-inch', 4799.00, 8, 5 
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'iPad Air');

INSERT INTO product (name, description, price, stock, low_stock_threshold) 
SELECT 'Apple Watch', 'Apple Watch Series 9', 2999.00, 15, 10 
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Apple Watch');

INSERT INTO product (name, description, price, stock, low_stock_threshold) 
SELECT 'Magic Mouse', 'Apple Magic Mouse 2', 549.00, 100, 20 
WHERE NOT EXISTS (SELECT 1 FROM product WHERE name = 'Magic Mouse');

INSERT INTO sales_order (order_no, customer_name, status, total_amount, remark)
SELECT 'SO202605011000001234', '张三', 'PENDING', 5999.00, '新客户首单'
WHERE NOT EXISTS (SELECT 1 FROM sales_order WHERE order_no = 'SO202605011000001234');

INSERT INTO sales_order (order_no, customer_name, status, total_amount, remark)
SELECT 'SO202605021000002345', '李四', 'PAID', 16898.00, '企业采购'
WHERE NOT EXISTS (SELECT 1 FROM sales_order WHERE order_no = 'SO202605021000002345');

INSERT INTO sales_order (order_no, customer_name, status, total_amount, remark)
SELECT 'SO202605031000003456', '王五', 'COMPLETED', 4799.00, 'VIP客户'
WHERE NOT EXISTS (SELECT 1 FROM sales_order WHERE order_no = 'SO202605031000003456');

INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal)
SELECT 
    (SELECT id FROM sales_order WHERE order_no = 'SO202605011000001234'),
    (SELECT id FROM product WHERE name = 'iPhone 15'),
    'iPhone 15', 5999.00, 1, 5999.00
WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = (SELECT id FROM sales_order WHERE order_no = 'SO202605011000001234'));

INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal)
SELECT 
    (SELECT id FROM sales_order WHERE order_no = 'SO202605021000002345'),
    (SELECT id FROM product WHERE name = 'MacBook Pro'),
    'MacBook Pro', 14999.00, 1, 14999.00
WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = (SELECT id FROM sales_order WHERE order_no = 'SO202605021000002345') AND product_id = (SELECT id FROM product WHERE name = 'MacBook Pro'));

INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal)
SELECT 
    (SELECT id FROM sales_order WHERE order_no = 'SO202605021000002345'),
    (SELECT id FROM product WHERE name = 'AirPods Pro'),
    'AirPods Pro', 1899.00, 1, 1899.00
WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = (SELECT id FROM sales_order WHERE order_no = 'SO202605021000002345') AND product_id = (SELECT id FROM product WHERE name = 'AirPods Pro'));

INSERT INTO order_item (order_id, product_id, product_name_snapshot, unit_price_snapshot, quantity, subtotal)
SELECT 
    (SELECT id FROM sales_order WHERE order_no = 'SO202605031000003456'),
    (SELECT id FROM product WHERE name = 'iPad Air'),
    'iPad Air', 4799.00, 1, 4799.00
WHERE NOT EXISTS (SELECT 1 FROM order_item WHERE order_id = (SELECT id FROM sales_order WHERE order_no = 'SO202605031000003456'));
