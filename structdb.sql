create database ecommerce1;
use  ecommerce1;


-- =====================================================
-- TẠO DATABASE
-- =====================================================
CREATE DATABASE IF NOT EXISTS ecommerce
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
 
USE ecommerce;
 
-- =====================================================
-- XÓA BẢNG CŨ NẾU CÓ
-- =====================================================
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
 
-- =====================================================
-- 1. USERS (500,000 dòng)
-- =====================================================
CREATE TABLE users (
    user_id         INT AUTO_INCREMENT PRIMARY KEY,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(15),
    full_name       VARCHAR(100),
    created_at      DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;
 
-- =====================================================
-- 2. CATEGORIES (500 dòng - Phân cấp 3 tầng)
-- =====================================================
CREATE TABLE categories (
    category_id     INT AUTO_INCREMENT PRIMARY KEY,
    parent_id       INT DEFAULT NULL,
    category_name   VARCHAR(100) NOT NULL,
    level           TINYINT NOT NULL DEFAULT 1,
    is_active       BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (parent_id) REFERENCES categories(category_id)
) ENGINE=InnoDB;
 
-- =====================================================
-- 3. PRODUCTS (200,000 dòng)
-- =====================================================
CREATE TABLE products (
    product_id          INT AUTO_INCREMENT PRIMARY KEY,
    category_id         INT NOT NULL,
    product_name        VARCHAR(300) NOT NULL,
    original_price      DECIMAL(12,2) NOT NULL,
    quantity            INT DEFAULT 0,
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    is_active           BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
) ENGINE=InnoDB;
 
-- =====================================================
-- 4. ORDERS (5,000,000 dòng)
-- =====================================================
CREATE TABLE orders (
    order_id            BIGINT NOT NULL AUTO_INCREMENT,
    user_id             INT NOT NULL,
    status              ENUM('pending','confirmed','shipping','delivered','cancelled') DEFAULT 'pending',
    created_at          DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (order_id)
) ENGINE=InnoDB;
 
-- =====================================================
-- 5. ORDER_ITEMS (12,000,000+ dòng)
-- =====================================================
CREATE TABLE order_items (
    order_item_id       BIGINT NOT NULL AUTO_INCREMENT,
    order_id            BIGINT NOT NULL,
    product_id          INT NOT NULL,
    category_id         INT NOT NULL,
    quantity            INT NOT NULL DEFAULT 1,
    unit_price          DECIMAL(12,2) NOT NULL,
    created_at          DATETIME NOT NULL,
    PRIMARY KEY (order_item_id)
) ENGINE=InnoDB;

ALTER TABLE order_items
ADD CONSTRAINT fk_order_item
FOREIGN KEY (order_id)
REFERENCES orders(order_id);

ALTER TABLE order_items
ADD CONSTRAINT fk_product_id
FOREIGN KEY (product_id)
REFERENCES products(product_id);

ALTER TABLE orders
ADD CONSTRAINT fk_user_id
FOREIGN KEY (user_id)
REFERENCES users(user_id);

ALTER TABLE order_items
DROP COLUMN category_id;
select count(*) from order_items;
select distinct year(created_at) from order_items;





