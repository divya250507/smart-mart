import db.DBConnection;
import model.Customer;
import model.Order;
import model.OrderItem;
import model.Product;
import service.AuthService;
import service.SalesService;
import util.ConsoleMenu;
import util.InputValidator;
import util.InvoiceExporter;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Entry point for SmartMart Sales & Inventory Management System console application.
 */
public class Main {

    private static final SalesService salesService = new SalesService();
    private static final AuthService authService = new AuthService();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================================================");
        System.out.println("            WELCOME TO SMARTMART MANAGEMENT SYSTEM                       ");
        System.out.println("=========================================================================");

        // Test Database Connectivity on Launch
        System.out.print("🔌 Initializing MySQL Database Connection... ");
        if (DBConnection.testConnection()) {
            System.out.println("✅ CONNECTED SUCCESSFULLY!");
        } else {
            System.out.println("⚠️  WARNING: Could not connect to MySQL Database!");
            System.out.println("   Please ensure MySQL server is running and database.sql is executed.");
            System.out.println("   DB URL: jdbc:mysql://localhost:3306/smartmart_db");
            System.out.println("   Continuing application with default fallback settings...\n");
        }

        // Automatic System Login Prompt (Default login available: admin / admin123)
        handleUserLogin(scanner);

        // Check for immediate Low Stock Warnings on startup
        checkAndNotifyLowStock();

        boolean running = true;
        while (running) {
            ConsoleMenu.printMainMenu(authService.getCurrentUser());
            int choice = InputValidator.readInt(scanner, "👉 Enter choice (0-6): ", 0, 6);

            switch (choice) {
                case 1:
                    handleCustomerManagement(scanner);
                    break;
                case 2:
                    handleProductManagement(scanner);
                    break;
                case 3:
                    handleOrderManagement(scanner);
                    break;
                case 4:
                    handleReports(scanner);
                    break;
                case 5:
                    checkAndNotifyLowStock();
                    break;
                case 6:
                    authService.logout();
                    System.out.println("🔒 Logged out successfully.");
                    handleUserLogin(scanner);
                    break;
                case 0:
                    running = false;
                    System.out.println("\n👋 Thank you for using SmartMart Sales & Inventory System. Goodbye!");
                    break;
            }
        }
        scanner.close();
    }

    // ============================================================
    // AUTHENTICATION HANDLER
    // ============================================================
    private static void handleUserLogin(Scanner scanner) {
        ConsoleMenu.printHeader("System Authentication Login");
        System.out.println("Press ENTER to use Quick Login as Admin, or type custom credentials.");
        System.out.print("Username (default: admin): ");
        String username = scanner.nextLine().trim();
        if (username.isEmpty()) username = "admin";

        System.out.print("Password (default: admin123): ");
        String password = scanner.nextLine().trim();
        if (password.isEmpty()) password = "admin123";

        if (authService.login(username, password)) {
            System.out.println("✅ Login Successful! Welcome " + authService.getCurrentUser().getUsername() + " (" + authService.getCurrentUser().getRole() + ")");
        } else {
            System.out.println("⚠️ Login Failed! Proceeding as Guest Cashier mode.");
        }
    }

    // ============================================================
    // 1. CUSTOMER MANAGEMENT
    // ============================================================
    private static void handleCustomerManagement(Scanner scanner) {
        boolean back = false;
        while (!back) {
            ConsoleMenu.printCustomerMenu();
            int choice = InputValidator.readInt(scanner, "👉 Choice: ", 0, 5);

            switch (choice) {
                case 1: // Add Customer
                    System.out.println("\n--- Add New Customer ---");
                    String name = InputValidator.readNonEmptyString(scanner, "Customer Name: ");
                    String phone = InputValidator.readValidPhone(scanner, "Phone Number (10 digits): ");
                    String email = InputValidator.readValidEmail(scanner, "Email Address: ");
                    String city = InputValidator.readNonEmptyString(scanner, "City: ");

                    Customer newCust = new Customer(name, phone, email, city);
                    if (salesService.registerCustomer(newCust)) {
                        System.out.println("✅ Customer registered successfully with ID: " + newCust.getCustomerId());
                    } else {
                        System.out.println("❌ Failed to add customer!");
                    }
                    break;

                case 2: // Update Customer
                    System.out.println("\n--- Update Customer ---");
                    int updateId = InputValidator.readInt(scanner, "Enter Customer ID to update: ", 1, Integer.MAX_VALUE);
                    Customer existing = salesService.findCustomerById(updateId);
                    if (existing == null) {
                        System.out.println("❌ Customer not found!");
                        break;
                    }
                    System.out.println("Current Info: " + existing);
                    String uName = InputValidator.readNonEmptyString(scanner, "New Name (" + existing.getCustomerName() + "): ");
                    String uPhone = InputValidator.readValidPhone(scanner, "New Phone (" + existing.getPhone() + "): ");
                    String uEmail = InputValidator.readValidEmail(scanner, "New Email (" + existing.getEmail() + "): ");
                    String uCity = InputValidator.readNonEmptyString(scanner, "New City (" + existing.getCity() + "): ");

                    existing.setCustomerName(uName);
                    existing.setPhone(uPhone);
                    existing.setEmail(uEmail);
                    existing.setCity(uCity);

                    if (salesService.updateCustomer(existing)) {
                        System.out.println("✅ Customer updated successfully!");
                    } else {
                        System.out.println("❌ Update failed!");
                    }
                    break;

                case 3: // Delete Customer
                    System.out.println("\n--- Delete Customer ---");
                    int delId = InputValidator.readInt(scanner, "Enter Customer ID to delete: ", 1, Integer.MAX_VALUE);
                    if (salesService.removeCustomer(delId)) {
                        System.out.println("✅ Customer ID #" + delId + " deleted successfully!");
                    } else {
                        System.out.println("❌ Deletion failed or Customer does not exist!");
                    }
                    break;

                case 4: // Search Customer
                    System.out.println("\n--- Search Customer ---");
                    String kw = InputValidator.readNonEmptyString(scanner, "Enter Name, Phone, or City keyword: ");
                    List<Customer> found = salesService.searchCustomers(kw);
                    ConsoleMenu.renderCustomerTable(found);
                    break;

                case 5: // View All
                    System.out.println("\n--- All Registered Customers ---");
                    ConsoleMenu.renderCustomerTable(salesService.getAllCustomers());
                    break;

                case 0:
                    back = true;
                    break;
            }
        }
    }

    // ============================================================
    // 2. PRODUCT MANAGEMENT
    // ============================================================
    private static void handleProductManagement(Scanner scanner) {
        boolean back = false;
        while (!back) {
            ConsoleMenu.printProductMenu();
            int choice = InputValidator.readInt(scanner, "👉 Choice: ", 0, 5);

            switch (choice) {
                case 1: // Add Product
                    System.out.println("\n--- Add New Product ---");
                    String pName = InputValidator.readNonEmptyString(scanner, "Product Name: ");
                    String cat = InputValidator.readNonEmptyString(scanner, "Category: ");
                    double price = InputValidator.readDouble(scanner, "Price (₹): ", 0.0);
                    int stock = InputValidator.readInt(scanner, "Initial Stock Quantity: ", 0, 100000);

                    Product newProd = new Product(pName, cat, price, stock);
                    if (salesService.addProduct(newProd)) {
                        System.out.println("✅ Product added successfully with ID: " + newProd.getProductId());
                    } else {
                        System.out.println("❌ Failed to add product!");
                    }
                    break;

                case 2: // Update Product
                    System.out.println("\n--- Update Product ---");
                    int pId = InputValidator.readInt(scanner, "Enter Product ID to update: ", 1, Integer.MAX_VALUE);
                    Product existingP = salesService.findProductById(pId);
                    if (existingP == null) {
                        System.out.println("❌ Product not found!");
                        break;
                    }
                    System.out.println("Current Info: " + existingP);
                    String upName = InputValidator.readNonEmptyString(scanner, "New Name (" + existingP.getProductName() + "): ");
                    String upCat = InputValidator.readNonEmptyString(scanner, "New Category (" + existingP.getCategory() + "): ");
                    double upPrice = InputValidator.readDouble(scanner, "New Price (" + existingP.getPrice() + "): ", 0.0);
                    int upStock = InputValidator.readInt(scanner, "New Stock (" + existingP.getStock() + "): ", 0, 100000);

                    existingP.setProductName(upName);
                    existingP.setCategory(upCat);
                    existingP.setPrice(upPrice);
                    existingP.setStock(upStock);

                    if (salesService.updateProduct(existingP)) {
                        System.out.println("✅ Product updated successfully!");
                    } else {
                        System.out.println("❌ Update failed!");
                    }
                    break;

                case 3: // Delete Product
                    System.out.println("\n--- Delete Product ---");
                    int delPId = InputValidator.readInt(scanner, "Enter Product ID to delete: ", 1, Integer.MAX_VALUE);
                    if (salesService.removeProduct(delPId)) {
                        System.out.println("✅ Product ID #" + delPId + " deleted successfully!");
                    } else {
                        System.out.println("❌ Deletion failed!");
                    }
                    break;

                case 4: // Search Product
                    System.out.println("\n--- Search Product ---");
                    String pKw = InputValidator.readNonEmptyString(scanner, "Enter Name or Category keyword: ");
                    List<Product> pFound = salesService.searchProducts(pKw);
                    ConsoleMenu.renderProductTable(pFound);
                    break;

                case 5: // View All
                    System.out.println("\n--- Current Inventory Products ---");
                    ConsoleMenu.renderProductTable(salesService.getAllProducts());
                    break;

                case 0:
                    back = true;
                    break;
            }
        }
    }

    // ============================================================
    // 3. ORDER MANAGEMENT & BILLING
    // ============================================================
    private static void handleOrderManagement(Scanner scanner) {
        boolean back = false;
        while (!back) {
            ConsoleMenu.printOrderMenu();
            int choice = InputValidator.readInt(scanner, "👉 Choice: ", 0, 3);

            switch (choice) {
                case 1: // Create Order
                    System.out.println("\n--- Create New Sales Order ---");
                    ConsoleMenu.renderCustomerTable(salesService.getAllCustomers());
                    int customerId = InputValidator.readInt(scanner, "Enter Customer ID for this order: ", 1, Integer.MAX_VALUE);
                    Customer cust = salesService.findCustomerById(customerId);
                    if (cust == null) {
                        System.out.println("❌ Invalid Customer ID!");
                        break;
                    }

                    Order newOrder = new Order(customerId);
                    boolean addingItems = true;

                    while (addingItems) {
                        System.out.println("\n--- Current Available Inventory ---");
                        ConsoleMenu.renderProductTable(salesService.getAllProducts());

                        int prodId = InputValidator.readInt(scanner, "Enter Product ID to add to cart: ", 1, Integer.MAX_VALUE);
                        Product prod = salesService.findProductById(prodId);
                        if (prod == null) {
                            System.out.println("❌ Invalid Product ID!");
                        } else {
                            int qty = InputValidator.readInt(scanner, "Enter Quantity (" + prod.getStock() + " available): ", 1, prod.getStock());
                            newOrder.addItem(new OrderItem(prod.getProductId(), prod.getProductName(), qty, prod.getPrice()));
                            System.out.printf("🛒 Added %d x '%s' to order cart.%n", qty, prod.getProductName());
                        }

                        int cont = InputValidator.readInt(scanner, "Add another item? (1 = Yes, 0 = Done & Checkout): ", 0, 1);
                        if (cont == 0) {
                            addingItems = false;
                        }
                    }

                    if (newOrder.getItems().isEmpty()) {
                        System.out.println("⚠️ Cart is empty. Order placement cancelled.");
                    } else {
                        System.out.println("\n--- Processing Order & Updating Database Inventory ---");
                        if (salesService.placeOrder(newOrder)) {
                            System.out.println("🎉 ORDER PLACED SUCCESSFULLY! Order ID: #" + newOrder.getOrderId());
                        } else {
                            System.out.println("❌ Order Placement Failed!");
                        }
                    }
                    break;

                case 2: // View Order Details & Print Invoice
                    int oId = InputValidator.readInt(scanner, "Enter Order ID: ", 1, Integer.MAX_VALUE);
                    Order order = salesService.getOrderDetails(oId);
                    if (order != null) {
                        Customer customer = salesService.findCustomerById(order.getCustomerId());
                        InvoiceExporter.exportInvoice(order, customer);
                    } else {
                        System.out.println("❌ Order #" + oId + " not found!");
                    }
                    break;

                case 3: // View All Orders
                    System.out.println("\n--- Sales Order History ---");
                    ConsoleMenu.renderOrderTable(salesService.getAllOrders());
                    break;

                case 0:
                    back = true;
                    break;
            }
        }
    }

    // ============================================================
    // 4. REPORTS & ANALYTICS
    // ============================================================
    private static void handleReports(Scanner scanner) {
        boolean back = false;
        while (!back) {
            ConsoleMenu.printReportsMenu();
            int choice = InputValidator.readInt(scanner, "👉 Select Report (0-6): ", 0, 6);

            switch (choice) {
                case 1: // Total Sales Summary
                    ConsoleMenu.printHeader("Report 1: Total Sales Overview");
                    Map<String, Object> overview = salesService.getTotalSalesOverview();
                    System.out.println("┌──────────────────────────────────┬────────────────────────┐");
                    System.out.println("│ Metric Name                      │ Value                  │");
                    System.out.println("├──────────────────────────────────┼────────────────────────┤");
                    System.out.printf("│ Total Orders Placed              │ %-22d │%n", overview.get("total_orders"));
                    System.out.printf("│ Grand Total Sales Revenue        │ ₹%-21.2f │%n", overview.get("grand_total_revenue"));
                    System.out.printf("│ Average Order Value              │ ₹%-21.2f │%n", overview.get("avg_order_value"));
                    System.out.printf("│ Minimum Order Value              │ ₹%-21.2f │%n", overview.get("min_order_value"));
                    System.out.printf("│ Maximum Order Value              │ ₹%-21.2f │%n", overview.get("max_order_value"));
                    System.out.println("└──────────────────────────────────┴────────────────────────┘");
                    break;

                case 2: // Best Selling Product
                    ConsoleMenu.printHeader("Report 2: Best Selling Products (GROUP BY, SUM)");
                    List<Map<String, Object>> bestSellers = salesService.getBestSellingProducts();
                    ConsoleMenu.renderReportTable(
                            bestSellers,
                            new String[]{"Product ID", "Product Name", "Category", "Units Sold", "Revenue (₹)"},
                            new String[]{"product_id", "product_name", "category", "total_units_sold", "total_revenue_generated"}
                    );
                    break;

                case 3: // Customer Purchase Report (INNER JOIN)
                    ConsoleMenu.printHeader("Report 3: Customer Purchase Report (INNER JOIN)");
                    List<Map<String, Object>> custPurchases = salesService.getCustomerPurchaseReport();
                    ConsoleMenu.renderReportTable(
                            custPurchases,
                            new String[]{"Cust ID", "Customer Name", "Phone", "City", "Orders Placed", "Total Spent (₹)"},
                            new String[]{"customer_id", "customer_name", "phone", "city", "total_orders_placed", "total_spent"}
                    );
                    break;

                case 4: // Customers Without Orders (LEFT JOIN)
                    ConsoleMenu.printHeader("Report 4: Customers Without Orders (LEFT JOIN)");
                    List<Map<String, Object>> noOrders = salesService.getCustomersWithoutOrders();
                    ConsoleMenu.renderReportTable(
                            noOrders,
                            new String[]{"Cust ID", "Customer Name", "Phone", "Email", "City"},
                            new String[]{"customer_id", "customer_name", "phone", "email", "city"}
                    );
                    break;

                case 5: // Top Customers
                    ConsoleMenu.printHeader("Report 5: Top Spending Customers (VIPs)");
                    List<Map<String, Object>> topCust = salesService.getTopCustomers(5);
                    ConsoleMenu.renderReportTable(
                            topCust,
                            new String[]{"Cust ID", "Customer Name", "Email", "Total Spent (₹)"},
                            new String[]{"customer_id", "customer_name", "email", "total_spent"}
                    );
                    break;

                case 6: // Monthly Sales Breakdown
                    ConsoleMenu.printHeader("Report 6: Monthly Sales Breakdown (Bonus)");
                    List<Map<String, Object>> monthly = salesService.getMonthlySalesReport();
                    ConsoleMenu.renderReportTable(
                            monthly,
                            new String[]{"Year", "Month", "Orders", "Monthly Revenue (₹)"},
                            new String[]{"sales_year", "sales_month", "total_orders", "monthly_revenue"}
                    );
                    break;

                case 0:
                    back = true;
                    break;
            }
        }
    }

    // ============================================================
    // BONUS: LOW STOCK ALERT NOTIFIER
    // ============================================================
    private static void checkAndNotifyLowStock() {
        List<Product> lowStock = salesService.checkLowStockAlerts(5);
        if (!lowStock.isEmpty()) {
            System.out.println("\n⚠️  -----------------------------------------------------------------");
            System.out.println("⚠️  LOW STOCK INVENTORY WARNING! The following items are running low:");
            System.out.println("⚠️  -----------------------------------------------------------------");
            for (Product p : lowStock) {
                System.out.printf("   • ID #%-3d | %-25s | Stock Left: %d units%n",
                        p.getProductId(), p.getProductName(), p.getStock());
            }
            System.out.println("⚠️  -----------------------------------------------------------------\n");
        }
    }
}
