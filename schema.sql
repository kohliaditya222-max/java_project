
CREATE DATABASE IF NOT EXISTS retail_billing;

USE retail_billing;

-- 1. Customers Table
CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category ENUM('Regular', 'Premium') NOT NULL
);

-- 2. Products Table
CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0)
);

-- 3. Bills Table
CREATE TABLE IF NOT EXISTS bills (
    bill_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    customer_discount DECIMAL(10,2) NOT NULL,
    coupon_discount DECIMAL(10,2) NOT NULL,
    discounted_amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    payment_fee DECIMAL(10,2) NOT NULL DEFAULT 0,
    final_payable DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id)
);

-- 4. Bill Items Table
CREATE TABLE IF NOT EXISTS bill_items (
    item_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    line_total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (bill_id)
        REFERENCES bills(bill_id),
    FOREIGN KEY (product_id)
        REFERENCES products(product_id)
);
