package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class representing an Order entity in SmartMart system.
 */
public class Order {
    private int orderId;
    private int customerId;
    private String customerName; // Convenient display field
    private Timestamp orderDate;
    private double totalAmount;
    private String status;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
        this.status = "COMPLETED";
    }

    public Order(int customerId) {
        this.customerId = customerId;
        this.status = "COMPLETED";
    }

    public Order(int orderId, int customerId, String customerName, Timestamp orderDate, double totalAmount, String status) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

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

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public void addItem(OrderItem item) {
        this.items.add(item);
    }

    public double calculateTotal() {
        double total = 0.0;
        for (OrderItem item : items) {
            total += item.getSubtotal();
        }
        this.totalAmount = total;
        return total;
    }

    @Override
    public String toString() {
        return String.format("Order [ID=%d, CustomerID=%d, Date=%s, Total=₹%.2f, Status='%s']",
                orderId, customerId, orderDate != null ? orderDate.toString() : "NOW", totalAmount, status);
    }
}
