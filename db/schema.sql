-- Kitchen POS System — Database Schema
-- Run: mysql -u root -p < db/schema.sql

CREATE DATABASE IF NOT EXISTS kitchen_pos CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE kitchen_pos;

-- ─── Users (customers) ───────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) NOT NULL,
    balance     DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ─── Staff (includes admin) ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS staff (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100) NOT NULL,
    role        ENUM('staff','admin') NOT NULL DEFAULT 'staff',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ─── Menu Categories ─────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS categories (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL UNIQUE,
    sort_order  INT NOT NULL DEFAULT 0
);

-- ─── Menu Items ──────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS menu_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    category_id INT NOT NULL,
    name        VARCHAR(120) NOT NULL,
    description TEXT,
    price       DECIMAL(10,2) NOT NULL,
    available   TINYINT(1) NOT NULL DEFAULT 1,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

-- ─── Orders ──────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS orders (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    status      ENUM('pending','confirmed','ready','completed','cancelled') NOT NULL DEFAULT 'pending',
    total       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    note        TEXT,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ─── Order Items ─────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS order_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    order_id    INT NOT NULL,
    item_id     INT NOT NULL,
    item_name   VARCHAR(120) NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    quantity    INT NOT NULL DEFAULT 1,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id)  REFERENCES menu_items(id)
);

-- ─── Deposits ────────────────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS deposits (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    amount      DECIMAL(10,2) NOT NULL,
    note        VARCHAR(255),
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- ─── Dedicated app DB user ───────────────────────────────────────────────────
CREATE USER IF NOT EXISTS 'pos_user'@'%' IDENTIFIED BY 'pos1234';
GRANT ALL PRIVILEGES ON kitchen_pos.* TO 'pos_user'@'%';
FLUSH PRIVILEGES;

-- ─── Seed Data ───────────────────────────────────────────────────────────────
INSERT IGNORE INTO staff (username, password, full_name, role) VALUES
    ('admin', '123', 'Administrator', 'admin'),
    ('staff1', '123', 'Kitchen Staff 1', 'staff');

INSERT IGNORE INTO users (username, password, full_name, balance) VALUES
    ('john', '123', 'John Doe', 500.00),
    ('jane', '123', 'Jane Smith', 300.00);

INSERT IGNORE INTO categories (name, sort_order) VALUES
    ('Appetizers', 1),
    ('Main Course', 2),
    ('Desserts', 3),
    ('Beverages', 4);

INSERT IGNORE INTO menu_items (category_id, name, description, price, available) VALUES
    (1, 'Spring Rolls', 'Crispy vegetable spring rolls (4 pcs)', 4.99, 1),
    (1, 'Chicken Wings', 'Spicy buffalo wings (6 pcs)', 7.99, 1),
    (1, 'Caesar Salad', 'Romaine lettuce, parmesan, croutons', 5.99, 1),
    (2, 'Grilled Chicken', 'Served with mashed potato and veggies', 12.99, 1),
    (2, 'Beef Burger', 'Double beef patty with fries', 10.99, 1),
    (2, 'Margherita Pizza', '12-inch classic margherita', 11.99, 1),
    (2, 'Pasta Carbonara', 'Creamy bacon and egg pasta', 9.99, 1),
    (3, 'Chocolate Cake', 'Rich dark chocolate slice', 4.99, 1),
    (3, 'Ice Cream', 'Three scoops your choice', 3.99, 1),
    (4, 'Coffee', 'Freshly brewed house blend', 2.50, 1),
    (4, 'Fresh Juice', 'Orange / Apple / Watermelon', 3.50, 1),
    (4, 'Soft Drink', 'Coke / Sprite / Fanta', 1.99, 1);
