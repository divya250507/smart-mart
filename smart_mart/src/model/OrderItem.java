package model;

/**
 * Model class representing an individual item within an Order.
 */
public class OrderItem {
    private int itemId;
    private int orderId;
    private int productId;
    private String productName; // Convenient display field
    private int quantity;
    private double price;

    public OrderItem() {}

    public OrderItem(int productId, String productName, int quantity, double price) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    public OrderItem(int itemId, int orderId, int productId, String productName, int quantity, double price) {
        this.itemId = itemId;
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public double getSubtotal() {
        return quantity * price;
    }

    @Override
    public String toString() {
        return String.format("Item [ProductID=%d, Name='%s', Qty=%d, UnitPrice=₹%.2f, Subtotal=₹%.2f]",
                productId, productName != null ? productName : "N/A", quantity, price, getSubtotal());
    }
}
