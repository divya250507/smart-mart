package dao;

import db.DBConnection;
import model.Order;
import model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for Orders and Order Items.
 * Manages atomic SQL transactions for order placement and stock consistency.
 */
public class OrderDAO {

    private final ProductDAO productDAO = new ProductDAO();

    /**
     * Transactional creation of Order and Order_Items.
     * Decrements inventory stock automatically and rolls back on failure.
     */
    public boolean createOrder(Order order) {
        String insertOrderSql = "INSERT INTO Orders (customer_id, total_amount, status) VALUES (?, ?, ?)";
        String insertItemSql = "INSERT INTO Order_Items (order_id, product_id, quantity, price) VALUES (?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // Begin ACID Transaction

            // 1. Insert Master Order record
            try (PreparedStatement pstmtOrder = conn.prepareStatement(insertOrderSql, Statement.RETURN_GENERATED_KEYS)) {
                pstmtOrder.setInt(1, order.getCustomerId());
                pstmtOrder.setDouble(2, order.getTotalAmount());
                pstmtOrder.setString(3, order.getStatus());

                int affected = pstmtOrder.executeUpdate();
                if (affected == 0) {
                    conn.rollback();
                    return false;
                }

                try (ResultSet rsKey = pstmtOrder.getGeneratedKeys()) {
                    if (rsKey.next()) {
                        order.setOrderId(rsKey.getInt(1));
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            }

            // 2. Insert Order Items & Update Product Stock
            try (PreparedStatement pstmtItem = conn.prepareStatement(insertItemSql)) {
                for (OrderItem item : order.getItems()) {
                    // Update Stock safely
                    boolean stockUpdated = productDAO.updateStock(conn, item.getProductId(), item.getQuantity());
                    if (!stockUpdated) {
                        System.err.println("❌ Stock deduction failed for Product ID: " + item.getProductId() + " (Insufficient stock)");
                        conn.rollback();
                        return false;
                    }

                    pstmtItem.setInt(1, order.getOrderId());
                    pstmtItem.setInt(2, item.getProductId());
                    pstmtItem.setInt(3, item.getQuantity());
                    pstmtItem.setDouble(4, item.getPrice());
                    pstmtItem.addBatch();
                }
                pstmtItem.executeBatch();
            }

            conn.commit(); // Commit Transaction on Success
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Order Creation Failed! Rolling back transaction. Error: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("❌ Rollback Error: " + ex.getMessage());
                }
            }
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("❌ Connection Close Error: " + e.getMessage());
                }
            }
        }
        return false;
    }

    /**
     * Retrieves an order by ID along with its customer name and line items.
     */
    public Order getOrderById(int orderId) {
        String orderSql = "SELECT o.*, c.customer_name FROM Orders o " +
                          "INNER JOIN Customers c ON o.customer_id = c.customer_id " +
                          "WHERE o.order_id = ?";
        String itemsSql = "SELECT oi.*, p.product_name FROM Order_Items oi " +
                          "INNER JOIN Products p ON oi.product_id = p.product_id " +
                          "WHERE oi.order_id = ?";

        Order order = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmtOrder = conn.prepareStatement(orderSql)) {

            pstmtOrder.setInt(1, orderId);
            try (ResultSet rsOrder = pstmtOrder.executeQuery()) {
                if (rsOrder.next()) {
                    order = new Order(
                            rsOrder.getInt("order_id"),
                            rsOrder.getInt("customer_id"),
                            rsOrder.getString("customer_name"),
                            rsOrder.getTimestamp("order_date"),
                            rsOrder.getDouble("total_amount"),
                            rsOrder.getString("status")
                    );
                }
            }

            if (order != null) {
                try (PreparedStatement pstmtItems = conn.prepareStatement(itemsSql)) {
                    pstmtItems.setInt(1, orderId);
                    try (ResultSet rsItems = pstmtItems.executeQuery()) {
                        while (rsItems.next()) {
                            OrderItem item = new OrderItem(
                                    rsItems.getInt("item_id"),
                                    rsItems.getInt("order_id"),
                                    rsItems.getInt("product_id"),
                                    rsItems.getString("product_name"),
                                    rsItems.getInt("quantity"),
                                    rsItems.getDouble("price")
                            );
                            order.addItem(item);
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Database Error (getOrderById): " + e.getMessage());
        }
        return order;
    }

    /**
     * Retrieves all orders with Customer Name.
     */
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.customer_name FROM Orders o " +
                     "INNER JOIN Customers c ON o.customer_id = c.customer_id " +
                     "ORDER BY o.order_id DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("order_id"),
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getTimestamp("order_date"),
                        rs.getDouble("total_amount"),
                        rs.getString("status")
                );
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Error (getAllOrders): " + e.getMessage());
        }
        return orders;
    }
}
