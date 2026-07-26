package model;

import java.sql.Timestamp;

/**
 * Model class representing a Customer entity in SmartMart system.
 */
public class Customer {
    private int customerId;
    private String customerName;
    private String phone;
    private String email;
    private String city;
    private Timestamp createdAt;

    // Default Constructor
    public Customer() {}

    // Constructor without ID (for creation)
    public Customer(String customerName, String phone, String email, String city) {
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
        this.city = city;
    }

    // Full Constructor
    public Customer(int customerId, String customerName, String phone, String email, String city, Timestamp createdAt) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.phone = phone;
        this.email = email;
        this.city = city;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("Customer [ID=%d, Name='%s', Phone='%s', Email='%s', City='%s']",
                customerId, customerName, phone, email, city);
    }
}
