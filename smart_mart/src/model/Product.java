package model;

import java.sql.Timestamp;

/**
 * Model class representing a Product entity in SmartMart inventory.
 */
public class Product {
    private int productId;
    private String productName;
    private String category;
    private double price;
    private int stock;
    private Timestamp createdAt;

    // Default Constructor
    public Product() {}

    // Constructor without ID (for creation)
    public Product(String productName, String category, double price, int stock) {
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    // Full Constructor
    public Product(int productId, String productName, String category, double price, int stock, Timestamp createdAt) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Product [ID=%d, Name='%s', Category='%s', Price=₹%.2f, Stock=%d]",
                productId, productName, category, price, stock);
    }
}
