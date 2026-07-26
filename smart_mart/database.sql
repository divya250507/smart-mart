-- ============================================================
-- SmartMart Sales & Inventory Management System Database Script
-- Database: MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS smartmart_db;
USE smartmart_db;

-- ------------------------------------------------------------
-- Table: Users (Bonus Feature - Authentication & Roles)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS Users;
CREATE TABLE Users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CASHIER'
);

-- ------------------------------------------------------------
-- Table: Customers
-- ------------------------------------------------------------
DROP TABLE IF EXISTS Order_Items;
DROP TABLE IF EXISTS Orders;
DROP TABLE IF EXISTS Products;
DROP TABLE IF EXISTS Customers;

CREATE TABLE Customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    city VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table: Products
-- ------------------------------------------------------------
CREATE TABLE Products (
    product_id INT AUTO_INCREMENT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    price DECIMAL(10, 2) NOT NULL CHECK (price >= 0),
    stock INT NOT NULL CHECK (stock >= 0),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ------------------------------------------------------------
-- Table: Orders
-- ------------------------------------------------------------
CREATE TABLE Orders (
    order_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    total_amount DECIMAL(10, 2) DEFAULT 0.00,
    status VARCHAR(20) DEFAULT 'COMPLETED',
    FOREIGN KEY (customer_id) REFERENCES Customers(customer_id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Table: Order_Items
-- ------------------------------------------------------------
CREATE TABLE Order_Items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES Products(product_id) ON DELETE CASCADE
);

-- ============================================================
-- SAMPLE DATA INSERTION FOR DEMONSTRATION & TESTING
-- ============================================================

-- Insert Users (Default credentials: admin/admin123, cashier/cashier123)
INSERT INTO Users (username, password, role) VALUES 
('admin', 'admin123', 'ADMIN'),
('cashier', 'cashier123', 'CASHIER');

-- Insert Sample Customers
INSERT INTO Customers (customer_name, phone, email, city) VALUES
('Rahul Sharma', '9876543210', 'rahul.sharma@example.com', 'Mumbai'),
('Priya Patel', '9812345678', 'priya.patel@example.com', 'Ahmedabad'),
('Amit Kumar', '9711223344', 'amit.kumar@example.com', 'Delhi'),
('Sneha Reddy', '9988776655', 'sneha.reddy@example.com', 'Hyderabad'),
('Vikram Singh', '9654321876', 'vikram.singh@example.com', 'Jaipur'),
('Anita Rao', '9543216789', 'anita.rao@example.com', 'Bengaluru');

-- Insert Sample Products (Including low stock item for alert testing)
INSERT INTO Products (product_name, category, price, stock) VALUES
('Wireless Mouse', 'Electronics', 699.00, 45),
('Mechanical Keyboard', 'Electronics', 2499.00, 18),
('USB-C Charging Cable', 'Accessories', 299.00, 100),
('Gaming Headset', 'Electronics', 3499.00, 12),
('Ergonomic Chair', 'Furniture', 8999.00, 4),    -- Low Stock (< 5)
('LED Desk Lamp', 'Home', 1299.00, 25),
('Stainless Water Bottle', 'Lifestyle', 499.00, 3), -- Low Stock (< 5)
('Bluetooth Speaker', 'Electronics', 1899.00, 30);

-- Insert Sample Orders
INSERT INTO Orders (customer_id, order_date, total_amount, status) VALUES
(1, '2026-05-10 10:30:00', 3198.00, 'COMPLETED'),
(2, '2026-06-15 14:15:00', 8999.00, 'COMPLETED'),
(1, '2026-06-20 11:45:00', 998.00, 'COMPLETED'),
(3, '2026-07-01 09:20:00', 3798.00, 'COMPLETED'),
(4, '2026-07-12 16:50:00', 699.00, 'COMPLETED');
-- Note: Anita Rao (ID 6) and Vikram Singh (ID 5) have no orders yet (for LEFT JOIN test)

-- Insert Sample Order Items
INSERT INTO Order_Items (order_id, product_id, quantity, price) VALUES
(1, 1, 1, 699.00),
(1, 2, 1, 2499.00),
(2, 5, 1, 8999.00),
(3, 3, 2, 299.00),
(3, 7, 1, 400.00),
(4, 4, 1, 3499.00),
(4, 3, 1, 299.00),
(5, 1, 1, 699.00);

-- Verify Sample Data
SELECT 'Customers Count' AS Metric, COUNT(*) AS Value FROM Customers
UNION ALL
SELECT 'Products Count', COUNT(*) FROM Products
UNION ALL
SELECT 'Orders Count', COUNT(*) FROM Orders;
