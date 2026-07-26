package service;

import dao.CustomerDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import dao.ReportDAO;
import model.Customer;
import model.Order;
import model.Product;
import util.InvoiceExporter;

import java.util.List;
import java.util.Map;

/**
 * Service class coordinating business operations for Sales, Inventory, and Analytics.
 */
public class SalesService {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    // ============================================================
    // CUSTOMER OPERATIONS
    // ============================================================

    public boolean registerCustomer(Customer customer) {
        return customerDAO.addCustomer(customer);
    }

    public boolean updateCustomer(Customer customer) {
        return customerDAO.updateCustomer(customer);
    }

    public boolean removeCustomer(int customerId) {
        return customerDAO.deleteCustomer(customerId);
    }

    public Customer findCustomerById(int customerId) {
        return customerDAO.getCustomerById(customerId);
    }

    public List<Customer> searchCustomers(String keyword) {
        return customerDAO.searchCustomers(keyword);
    }

    public List<Customer> getAllCustomers() {
        return customerDAO.getAllCustomers();
    }

    // ============================================================
    // PRODUCT OPERATIONS
    // ============================================================

    public boolean addProduct(Product product) {
        return productDAO.addProduct(product);
    }

    public boolean updateProduct(Product product) {
        return productDAO.updateProduct(product);
    }

    public boolean removeProduct(int productId) {
        return productDAO.deleteProduct(productId);
    }

    public Product findProductById(int productId) {
        return productDAO.getProductById(productId);
    }

    public List<Product> searchProducts(String keyword) {
        return productDAO.searchProducts(keyword);
    }

    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    public List<Product> checkLowStockAlerts(int threshold) {
        return productDAO.getLowStockProducts(threshold);
    }

    // ============================================================
    // ORDER & INVOICE OPERATIONS
    // ============================================================

    public boolean placeOrder(Order order) {
        if (order == null || order.getItems().isEmpty()) {
            System.err.println("❌ Cannot place empty order!");
            return false;
        }

        // Verify customer existence
        Customer customer = customerDAO.getCustomerById(order.getCustomerId());
        if (customer == null) {
            System.err.println("❌ Customer ID #" + order.getCustomerId() + " does not exist!");
            return false;
        }

        // Calculate total amount
        order.calculateTotal();

        // Process atomic transaction in DB
        boolean success = orderDAO.createOrder(order);
        if (success) {
            order.setCustomerName(customer.getCustomerName());
            // Automatically export invoice text file
            InvoiceExporter.exportInvoice(order, customer);
        }
        return success;
    }

    public Order getOrderDetails(int orderId) {
        return orderDAO.getOrderById(orderId);
    }

    public List<Order> getAllOrders() {
        return orderDAO.getAllOrders();
    }

    // ============================================================
    // REPORT OPERATIONS
    // ============================================================

    public Map<String, Object> getTotalSalesOverview() {
        return reportDAO.getTotalSalesOverview();
    }

    public List<Map<String, Object>> getBestSellingProducts() {
        return reportDAO.getBestSellingProducts();
    }

    public List<Map<String, Object>> getCustomerPurchaseReport() {
        return reportDAO.getCustomerPurchaseReport();
    }

    public List<Map<String, Object>> getCustomersWithoutOrders() {
        return reportDAO.getCustomersWithoutOrders();
    }

    public List<Map<String, Object>> getTopCustomers(int limit) {
        return reportDAO.getTopCustomers(limit);
    }

    public List<Map<String, Object>> getMonthlySalesReport() {
        return reportDAO.getMonthlySalesReport();
    }
}
