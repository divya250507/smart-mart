# SmartMart Sales & Inventory Management System 🛒📦

A production-ready Java console-based Sales & Inventory Management application built using **Java (OOP)**, **JDBC**, and **MySQL Database**. Designed following standard Data Access Object (DAO) software architectural patterns, ACID-compliant database transaction management, and responsive CLI user interfaces.

---

## 📌 Table of Contents
- [Project Overview](#-project-overview)
- [Key Features](#-key-features)
- [Bonus Features](#-bonus-features)
- [Technology Stack](#-technology-stack)
- [Package Architecture](#-package-architecture)
- [Database Schema & ER Diagram](#-database-schema--er-diagram)
- [Required SQL Concepts Demonstrated](#-required-sql-concepts-demonstrated)
- [Installation & Setup Guide](#-installation--setup-guide)
- [Sample Console Execution & Output](#-sample-console-execution--output)
- [Evaluation Compliance Matrix](#-evaluation-compliance-matrix)

---

## 🎯 Project Overview

**SmartMart** enables retail store managers, administrators, and cashiers to seamlessly maintain customer records, track real-time stock levels, record multi-item purchase orders, and generate detailed business analytical reports.

---

## ✨ Key Features

### 1. 👤 Customer Management
- **Add Customer**: Register customers with validation for email and phone numbers.
- **Update Customer**: Modify customer details (Name, Phone, Email, City).
- **Delete Customer**: Remove customer profile with cascade handling.
- **Search Customer**: Query customers by ID, Name, Phone, or City using SQL `LIKE`.
- **View All**: Tabular ASCII display of all customer records.

### 2. 📦 Product & Inventory Management
- **Add Product**: Add inventory items with Category, Price, and Stock constraints.
- **Update Product**: Adjust prices, update stock levels, or update item details.
- **Delete Product**: Remove product from catalog.
- **Search Product**: Instant search across Product Name and Category.
- **View All**: Comprehensive inventory listing with real-time stock indicators.

### 3. 🛒 Order Management & Billing
- **Interactive Multi-Item Cart**: Select customer, add multiple products with quantity verification.
- **ACID Transaction Safety**: Uses `Connection.setAutoCommit(false)`, `commit()`, and `rollback()` to guarantee product stock is decrements atomically during order placement.
- **Bill Calculation & Tax**: Auto computes subtotal, 5% GST tax, and grand total.
- **Print Invoice**: Render structured itemized Tax Invoices directly to console.

### 4. 📊 Sales & Business Reports (SQL Analytics)
- **Total Sales Overview**: Aggregate metrics using `COUNT()`, `SUM()`, `AVG()`, `MIN()`, and `MAX()`.
- **Best Selling Products**: Ranks top products by units sold using `INNER JOIN`, `SUM()`, and `GROUP BY`.
- **Customer Purchase Report**: Computes total orders and total spent per customer using `INNER JOIN`.
- **Customers Without Orders**: Identifies inactive customers using `LEFT JOIN` where order ID is `NULL`.
- **Top Customers (VIPs)**: Top spending customers ordered by total revenue.

---

## 🌟 Bonus Features Included

1. **🔒 System Authentication & Roles**: Login screen with `ADMIN` and `CASHIER` roles.
2. **🔔 Low Stock Alert System**: Automatic warning notification on startup for items with stock $\le 5$.
3. **📅 Monthly Sales Analytics Report**: Aggregates sales figures by Year and Month (`GROUP BY YEAR(), MONTH()`).
4. **💾 Export Invoice to File**: Auto-saves text invoices to `./invoices/invoice_ORDER_<ID>.txt`.
5. **🛡️ Input Validation**: Regex-based verification for email, phone numbers, and boundary-checked numbers.

---

## 🛠️ Technology Stack

- **Programming Language**: Java (JDK 8 / 11 / 17 / 21+)
- **Database Server**: MySQL Server 8.0+
- **Database Driver**: MySQL Connector/J JDBC Driver (`mysql-connector-j-8.x.jar`)
- **Architecture**: MVC / DAO Pattern (Data Access Object)
- **Version Control**: Git & GitHub

---

## 📂 Package Architecture

```
src/
├── Main.java                        # System Entry Point & Menu Dispatcher
├── db/
│   └── DBConnection.java            # JDBC Singleton Connection Manager
├── model/                           # Domain Entities
│   ├── Customer.java
│   ├── Product.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── User.java
├── dao/                             # SQL Data Access Layer
│   ├── CustomerDAO.java
│   ├── ProductDAO.java
│   ├── OrderDAO.java
│   └── ReportDAO.java
├── service/                         # Business Logic & Orchestration
│   ├── SalesService.java
│   └── AuthService.java
└── util/                            # Helper Utilities
    ├── ConsoleMenu.java
    ├── InputValidator.java
    └── InvoiceExporter.java
```

---

## 🗄️ Database Schema & ER Diagram

### Database Tables:
1. `Users` (`user_id`, `username`, `password`, `role`)
2. `Customers` (`customer_id`, `customer_name`, `phone`, `email`, `city`, `created_at`)
3. `Products` (`product_id`, `product_name`, `category`, `price`, `stock`, `created_at`)
4. `Orders` (`order_id`, `customer_id`, `order_date`, `total_amount`, `status`)
5. `Order_Items` (`item_id`, `order_id`, `product_id`, `quantity`, `price`)

### Entity Relationship Diagram (Mermaid):

```mermaid
erDiagram
    CUSTOMERS ||--o{ ORDERS : "places"
    ORDERS ||--|{ ORDER_ITEMS : "contains"
    PRODUCTS ||--o{ ORDER_ITEMS : "included in"
    USERS {
        int user_id PK
        string username
        string password
        string role
    }
    CUSTOMERS {
        int customer_id PK
        string customer_name
        string phone
        string email
        string city
    }
    PRODUCTS {
        int product_id PK
        string product_name
        string category
        decimal price
        int stock
    }
    ORDERS {
        int order_id PK
        int customer_id FK
        datetime order_date
        decimal total_amount
        string status
    }
    ORDER_ITEMS {
        int item_id PK
        int order_id FK
        int product_id FK
        int quantity
        decimal price
    }
```

---

## 📑 Required SQL Concepts Demonstrated

| SQL Concept | Query Implementation Context |
| :--- | :--- |
| **`INSERT`** | `INSERT INTO Customers ...`, `INSERT INTO Orders ...`, `INSERT INTO Order_Items ...` |
| **`UPDATE`** | `UPDATE Products SET stock = stock - ? WHERE product_id = ? AND stock >= ?` |
| **`DELETE`** | `DELETE FROM Customers WHERE customer_id = ?` (with foreign key cascades) |
| **`SELECT`** | Parametrized search queries filtering by ID, Name, Category, or Phone |
| **`INNER JOIN`** | Customer Purchase Report joining `Customers` and `Orders` table |
| **`LEFT JOIN`** | Finding customers without orders: `Customers LEFT JOIN Orders WHERE order_id IS NULL` |
| **`COUNT()`** | Total count of orders placed in sales overview report |
| **`SUM()`** | Total revenue generated per customer and per product |
| **`AVG()`** | Average Order Value (AOV) computation across all orders |
| **`MAX()` / `MIN()`** | Maximum and minimum transaction amount calculation |
| **`GROUP BY`** | Aggregating revenue per product, per customer, and per calendar month |
| **`ORDER BY`** | Ranking top products and top spending customers in descending order |
| **`PreparedStatement`** | Sanitized SQL execution across all DAOs to prevent SQL Injection attacks |

---

## 🚀 Installation & Setup Guide

### Step 1: Database Setup
1. Start your local MySQL Server (e.g., via MySQL Workbench, XAMPP, or Command Line).
2. Execute the `database.sql` script included in the root folder:
   ```bash
   mysql -u root -p < database.sql
   ```

### Step 2: Configure Credentials
Default database settings in `src/db/DBConnection.java`:
- **Host**: `localhost:3306`
- **Database**: `smartmart_db`
- **User**: `root`
- **Password**: `root`

*(You can override credentials by setting environment variables `DB_USER` and `DB_PASS` or modifying `DBConnection.java`).*

### Step 3: Compile & Run Application

#### Option A: Command Line
```bash
# Compile all source files into bin directory (include mysql connector jar if present)
javac -d bin -cp "lib/*;." src/db/*.java src/model/*.java src/dao/*.java src/service/*.java src/util/*.java src/Main.java

# Run Application
java -cp "bin;lib/*;." Main
```

#### Option B: VS Code / IntelliJ IDEA
1. Open the project folder in your IDE.
2. Add `mysql-connector-j-8.x.jar` as a Project Library dependency.
3. Open `src/Main.java` and click **Run**.

---

## 🖥️ Sample Console Execution & Output

### 1. Main System Menu
```text
┌───────────────────────────────────────────────────────────────────────┐
│              SMARTMART SALES & INVENTORY MANAGEMENT                   │
└───────────────────────────────────────────────────────────────────────┘
 👤 Active User: admin (ADMIN)
─────────────────────────────────────────────────────────────────────────
  1. 👤 Customer Management
  2. 📦 Product & Inventory Management
  3. 🛒 Order Management & Billing
  4. 📊 Sales & Business Reports
  5. 🔔 Check Low Stock Alerts
  6. 🔑 Logout / Switch User
  0. 🚪 Exit Application
─────────────────────────────────────────────────────────────────────────
```

### 2. Formatted Tax Invoice Output
```text
========================================================================
                     SMARTMART RETAIL STORE                              
                     TAX INVOICE & RECEIPT                              
========================================================================
 Invoice No   : INV-00001                        Date: 2026-07-25 14:30:00
 Customer ID  : 1                                Status: COMPLETED
 Customer Name: Rahul Sharma
 Phone / Email: 9876543210 | rahul.sharma@example.com
 City         : Mumbai
------------------------------------------------------------------------
 ID    Product Name                   Qty      Unit Price   Subtotal    
------------------------------------------------------------------------
 1     Wireless Mouse                 1        ₹699.00      ₹699.00     
 2     Mechanical Keyboard            1        ₹2499.00     ₹2499.00    
------------------------------------------------------------------------
                                       Subtotal    : ₹3198.00
                                       GST (5%)    : ₹159.90
                                       GRAND TOTAL : ₹3357.90
========================================================================
                 Thank you for shopping at SmartMart!                    
========================================================================
```

---

## 📊 Evaluation Compliance Matrix

| Criteria | Weight | Implementation Details |
| :--- | :---: | :--- |
| **Code Organization** | 20% | Standard MVC/DAO package structure (`model`, `dao`, `db`, `service`, `util`). |
| **Database Design** | 15% | Normalised tables (`Customers`, `Products`, `Orders`, `Order_Items`, `Users`) with Foreign Keys & Constraints. |
| **JDBC Implementation**| 20% | `PreparedStatement`, transaction rollback (`setAutoCommit(false)`), ResultSet mapping. |
| **SQL Queries & Reports**| 20% | All required queries (`INNER JOIN`, `LEFT JOIN`, aggregate functions, `GROUP BY`, `ORDER BY`). |
| **GitHub Repo & README**| 15% | Professional `README.md`, `database.sql`, `.gitignore`, and structured folder structure. |
| **Code Quality** | 10% | Clean formatting, comments, robust input validation, exception handling, and bonus features. |
