import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Pattern;

public class K2703387_FreshMartSystem {
    private static K2703387_InventoryManager inventory = new K2703387_InventoryManager();
    private static List<K2703387_Customer> customers = new ArrayList<>();
    private static List<K2703387_Order> allOrders = new ArrayList<>();
    private static K2703387_Administrator admin = new K2703387_Administrator("ADM01",
            "System Admin", "admin@freshmart.lk", "0112345678");
    private static Scanner scanner = new Scanner(System.in);
    private static int orderCounter = 1001;

    // Regex patterns for strict validation
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,12}$");
    private static final Pattern NIC_PATTERN = Pattern.compile("^([0-9]{9}[vVxX]|[0-9]{12})$");

    // Safe input reader to prevent NoSuchElementException
    private static String safeReadLine() {
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }
        return "";
    }

    public static void main(String[] args) {
        seedInitialData();
        boolean running = true;

        while (running) {
            System.out.println("\n==============================================");
            System.out.println("   FRESHMART GROCERY DELIVERY SYSTEM (CLI)");
            System.out.println("==============================================");
            System.out.println("1. Administrator Portal");
            System.out.println("2. Customer Portal");
            System.out.println("0. Exit");
            System.out.print("Select option: ");

            String choice = safeReadLine();
            switch (choice) {
                case "1": adminMenu(); break;
                case "2": customerPortalEntry(); break;
                case "0": running = false; System.out.println("Exiting FreshMart System. Goodbye!"); break;
                default: System.out.println("Invalid option. Try again.");
            }
        }
    }

    private static void seedInitialData() {
        inventory.addProduct(new K2703387_Product("V001", "Organic Carrots (1kg)", "Vegetables", 450.0, 250));
        inventory.addProduct(new K2703387_Product("V002", "Green Beans (1kg)", "Vegetables", 520.0, 3));
        inventory.addProduct(new K2703387_Product("F001", "Cavendish Bananas (1kg)", "Fruits", 380.0, 300));
        inventory.addProduct(new K2703387_Product("F002", "Red Apples (1kg)", "Fruits", 1100.0, 0));
        inventory.addProduct(new K2703387_Product("D001", "Fresh Milk 1L", "Dairy", 550.0, 5));
        inventory.addProduct(new K2703387_Product("D002", "Cheddar Cheese 500g", "Dairy", 4850.0, 40));
        inventory.addProduct(new K2703387_Product("H001", "Laundry Detergent 2kg", "Household Essentials", 2400.0, 20));
        inventory.addProduct(new K2703387_Product("H002", "Dishwash Liquid 1L", "Household Essentials", 850.0, 100));
    }

    private static void adminMenu() {
        admin.displayDashboard();
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Administrator Options ---");
            System.out.println("1. Add New Product");
            System.out.println("2. Update Product Details");
            System.out.println("3. Remove Product");
            System.out.println("4. Update Stock Quantity & Status");
            System.out.println("5. View Inventory by Category");
            System.out.println("6. View All Products");
            System.out.println("7. Advance Order Status ");
            System.out.println("0. Back to Main Menu");
            System.out.print("Choice: ");

            switch (safeReadLine()) {
                case "1":
                    System.out.print("Product ID: ");
                    String id = safeReadLine().trim();

                    // Check duplicate ID before collecting the remaining details
                    if (inventory.findById(id) != null) {
                        System.out.println(
                            "DUPLICATE PRODUCT ID: " + id
                            + " already exists. Please use another Product ID."
                        );
                        break;
                    }

                    if (id.isEmpty()) {
                        System.out.println("INVALID PRODUCT ID. ID cannot be empty.");
                        break;
                    }

                    System.out.print("Product Name: ");
                    String name = safeReadLine();

                    System.out.print(
                        "Category (Vegetables/Fruits/Dairy/Household Essentials): "
                    );
                    String cat = safeReadLine();

                    System.out.print("Unit Price (LKR): ");
                    double price = Double.parseDouble(safeReadLine());

                    System.out.print("Stock Quantity: ");
                    int qty = Integer.parseInt(safeReadLine());

                    if (price <= 0 || qty < 0) {
                        System.out.println(
                            "INVALID PRODUCT DETAILS: Price must be positive "
                            + "and stock quantity cannot be negative."
                        );
                        break;
                    }

                    K2703387_Product newProduct =
                        new K2703387_Product(id, name, cat, price, qty);

                    if (inventory.addProduct(newProduct)) {
                        System.out.println("Product added successfully!");
                    }

                    break;

                case "2":
                    System.out.print("Enter Product ID to update: ");
                    String oldId = safeReadLine().trim();

                    K2703387_Product up = inventory.findById(oldId);

                    if (up == null) {
                        System.out.println("Product not found.");
                        break;
                    }

                    System.out.print(
                        "New Product ID (" + up.getProductId()
                        + ") - Press Enter to keep existing ID: "
                    );
                    String newId = safeReadLine().trim();

                    // Update ID only when a new ID is entered
                    if (!newId.isEmpty()) {
                        if (!inventory.updateProductId(oldId, newId)) {
                            System.out.println(
                                "Product update cancelled. Existing details remain unchanged."
                            );
                            break;
                        }
                    }

                    System.out.print("New Name (" + up.getProductName() + "): ");
                    String nName = safeReadLine();
                    if (!nName.isEmpty()) {
                        up.setProductName(nName);
                    }

                    System.out.print("New Price (" + up.getUnitPrice() + "): ");
                    String nPrice = safeReadLine();
                    if (!nPrice.isEmpty()) {
                        double updatedPrice = Double.parseDouble(nPrice);
                        if (updatedPrice <= 0) {
                            System.out.println(
                                "INVALID PRICE: Price must be greater than zero."
                            );
                            break;
                        }
                        up.setUnitPrice(updatedPrice);
                    }

                    System.out.println("Product updated successfully.");
                    break;

                case "3":
                    System.out.print("Enter Product ID to remove: ");
                    String removeId = safeReadLine().trim();

                    K2703387_Product productToRemove = inventory.findById(removeId);

                    if (productToRemove == null) {
                        System.out.println(
                            "Product not found. No inventory changes were made."
                        );
                        break;
                    }

                    boolean removed = inventory.removeProduct(removeId);

                    if (removed) {
                        System.out.println(
                            "Product " + removeId + " removed successfully."
                        );
                    } else {
                        System.out.println("Product removal failed.");
                    }

                    break;

                case "4":
                    System.out.print("Enter Product ID: ");
                    K2703387_Product sp = inventory.findById(safeReadLine());

                    if (sp == null) {
                        System.out.println("Product not found.");
                        break;
                    }

                    System.out.print("Enter new stock quantity: ");

                    try {
                        int newQuantity = Integer.parseInt(safeReadLine());

                        if (newQuantity < 0) {
                            System.out.println(
                                "INVALID STOCK QUANTITY: Negative stock quantities are not allowed."
                            );
                            break;
                        }

                        sp.setStockQuantity(newQuantity);

                        System.out.println("Stock quantity updated successfully.");
                        System.out.println("Updated Status: " + sp.getStockStatus());

                    } catch (NumberFormatException e) {
                        System.out.println("INVALID INPUT: Please enter a whole number.");
                    }

                    break;

                case "5":
                    System.out.print("Enter Category (Vegetables - Fruits - Dairy - Household Essentials): ");
                    inventory.viewInventoryByCategory(safeReadLine());
                    break;
                case "6":
                    inventory.viewAllInventory();
                    break;
                case "7":
                    if (allOrders.isEmpty()) { System.out.println("No orders in system."); break; }
                    for (K2703387_Order o : allOrders) {
                        System.out.println(o.getOrderId() + " -> Current Status: " + o.getState().getStatusName());
                    }
                    System.out.print("Enter Order ID to advance state (e.g., 1001 or ORD-1001): ");
                    String oid = safeReadLine();
                    if (!oid.toUpperCase().startsWith("ORD-")) oid = "ORD-" + oid;
                    boolean foundOrder = false;
                    for (K2703387_Order o : allOrders) {
                        if (o.getOrderId().equalsIgnoreCase(oid)) {
                            o.nextState();
                            foundOrder = true;
                        }
                    }
                    if (!foundOrder) System.out.println("Order ID not found.");
                    break;
                case "0": back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void customerPortalEntry() {
        System.out.println("\n--- Customer Portal ---");
        System.out.println("1. Register New Account");
        System.out.println("2. Enter Existing Customer ID or NIC");
        System.out.println("0. Back to Main Menu");
        System.out.print("Choice: ");

        String choice = safeReadLine();
        if (choice.equals("1")) {
            registerCustomer();
        } else if (choice.equals("2")) {
            loginCustomer();
        }
    }

    private static void registerCustomer() {
        System.out.println("\n--- Customer Registration ---");

        String nic = "";
        while (true) {
            System.out.print("NIC (e.g., 951234567V or 12 digits): ");
            nic = safeReadLine();

            if (!NIC_PATTERN.matcher(nic).matches()) {
                System.out.println("INVALID NIC: Please enter a valid Sri Lankan NIC.");
                continue;
            }

            // Check whether the NIC is already registered
            boolean nicExists = false;

            for (K2703387_Customer c : customers) {
                if (c.getNic() != null && c.getNic().equalsIgnoreCase(nic)) {
                    nicExists = true;
                    break;
                }
            }

            if (nicExists) {
                System.out.println("DUPLICATE NIC: This NIC is already registered. Please use another NIC.");
                continue;
            }

            break;
        }

        String name = "";
        while (true) {
            System.out.print("Full Name: ");
            name = safeReadLine();
            if (name.matches("^[a-zA-Z\\s]{3,50}$")) break;
            System.out.println("INVALID NAME: Name must contain only alphabetic characters and spaces (at least 3 characters).");
        }

        String phone = "";
        while (true) {
            System.out.print("Contact Number: ");
            phone = safeReadLine();
            if (PHONE_PATTERN.matcher(phone).matches()) break;
            System.out.println("INVALID PHONE: Enter a valid 10 to 12 digit phone number.");
        }

        String addr = "";
        while (true) {
            System.out.print("Delivery Address: ");
            addr = safeReadLine();
            if (addr.length() >= 5 && !addr.matches("^[\\W_]+$")) break;
            System.out.println("INVALID ADDRESS: Address must be meaningful and at least 5 characters long.");
        }

        String email = "";
        while (true) {
            System.out.print("Email Address: ");
            email = safeReadLine();
            if (EMAIL_PATTERN.matcher(email).matches()) break;
            System.out.println("INVALID EMAIL: Please enter a properly formatted email address.");
        }

        String cid = "CUST0" + (customers.size() + 1);
        K2703387_Customer current = new K2703387_Customer(cid, nic, name, email, phone, addr);
        customers.add(current);
        System.out.println("\nRegistration successful! Welcome, " + name + " (Customer ID: " + cid + ")");
        customerMenu(current);
    }

    private static void loginCustomer() {
        if (customers.isEmpty()) {
            System.out.println("No registered customers found in the system. Please register first.");
            return;
        }
        System.out.print("Enter your Customer ID (e.g., CUST01) or NIC: ");
        String key = safeReadLine();

        K2703387_Customer found = null;
        for (K2703387_Customer c : customers) {
            if ((c.getCustomerId() != null && c.getCustomerId().equalsIgnoreCase(key)) ||
                (c.getNic() != null && c.getNic().equalsIgnoreCase(key))) {
                found = c;
                break;
            }
        }

        if (found == null) {
            System.out.println("Customer not found with ID or NIC: " + key);
        } else {
            System.out.println("\nLogin successful! Welcome back, " + found.getFullName() + " (" + found.getCustomerId() + ")");
            customerMenu(found);
        }
    }

    private static void customerMenu(K2703387_Customer current) {
        current.displayDashboard();
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Customer Options ---");
            System.out.println("1. Update Account Details");
            System.out.println("2. Browse Products by Category");
            System.out.println("3. Search Products by Name or ID");
            System.out.println("4. Place Delivery Order");
            System.out.println("5. View Order History & Invoices");
            System.out.println("6. Cancel Order");
            System.out.println("0. Logout");
            System.out.print("Choice: ");

            switch (safeReadLine()) {
                case "1":
                    System.out.print("New Contact (" + current.getContactNumber() + "): ");
                    String np = safeReadLine();
                    if (!np.isEmpty()) current.setContactNumber(np);
                    System.out.print("New Delivery Address (" + current.getDeliveryAddress() + "): ");
                    String na = safeReadLine();
                    if (!na.isEmpty()) current.setDeliveryAddress(na);
                    System.out.print("New Email (" + current.getEmail() + "): ");
                    String ne = safeReadLine();
                    if (!ne.isEmpty()) current.setEmail(ne);
                    System.out.println("Account updated.");
                    break;
                case "2":
                    System.out.print("Category (Vegetables - Fruits - Dairy - Household Essentials): ");
                    inventory.viewInventoryByCategory(safeReadLine());
                    break;
                case "3":
                    System.out.print("Enter Product Name or ID: ");
                    List<K2703387_Product> foundProds = inventory.searchProducts(safeReadLine());
                    if (foundProds.isEmpty()) System.out.println("No matching products.");
                    else foundProds.forEach(System.out::println);
                    break;
                case "4":
                    placeOrderFlow(current);
                    break;
                case "5":
                    manageOrderHistoryAndInvoices(current);
                    break;
                case "6":
                    System.out.print("Order ID to cancel (e.g., 1001 or ORD-1001): ");
                    String cancelId = safeReadLine();
                    if (!cancelId.toUpperCase().startsWith("ORD-")) cancelId = "ORD-" + cancelId;

                    boolean orderFound = false;
                    for (K2703387_Order o : current.getOrderHistory()) {
                        if (o.getOrderId().equalsIgnoreCase(cancelId)) {
                            orderFound = true;
                            String status = o.getState().getStatusName();
                            if (status.equalsIgnoreCase("Placed")) {
                                o.cancelOrder();
                            } else {
                                System.out.println(" Cannot cancel order '" + o.getOrderId() + "' because its current status is '" + status + "'. Orders can only be cancelled while in 'Placed' status.");
                            }
                        }
                    }
                    if (!orderFound) {
                        System.out.println("Order ID not found in your order history.");
                    }
                    break;
                case "0": back = true; break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private static void manageOrderHistoryAndInvoices(K2703387_Customer current) {
        List<K2703387_Order> history = current.getOrderHistory();
        if (history.isEmpty()) {
            System.out.println("\n[INFO] You have no past orders in your history.");
            return;
        }

        boolean exitSubMenu = false;
        while (!exitSubMenu) {
            System.out.println("\n==============================================");
            System.out.println("           YOUR ORDER HISTORY SUMMARY         ");
            System.out.println("==============================================");
            System.out.printf("%-12s | %-16s | %-15s | %-12s\n", "Order ID", "Delivery Date", "Status", "Total (LKR)");
            System.out.println("----------------------------------------------");
            for (K2703387_Order o : history) {
                System.out.printf("%-12s | %-16s | %-15s | LKR %10.2f\n",
                        o.getOrderId(),
                        o.getDeliveryDate(),
                        o.getState().getStatusName(),
                        o.getFinalPayableAmount());
            }
            System.out.println("==============================================");
            System.out.println("1. View Detailed Invoice for a Specific Order");
            System.out.println("2. View All Invoices (Full Printout)");
            System.out.println("0. Back to Customer Menu");
            System.out.print("Select option: ");

            String subChoice = safeReadLine();
            switch (subChoice) {
                case "1":
                    System.out.print("Enter Order ID (e.g., 1001 or ORD-1001): ");
                    String inputId = safeReadLine();
                    if (!inputId.toUpperCase().startsWith("ORD-")) inputId = "ORD-" + inputId;

                    boolean found = false;
                    for (K2703387_Order o : history) {
                        if (o.getOrderId().equalsIgnoreCase(inputId)) {
                            System.out.println(o.getInvoiceText());
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        System.out.println("[ERROR] Order ID '" + inputId + "' was not found in your history.");
                    }
                    break;
                case "2":
                    for (K2703387_Order o : history) {
                        System.out.println(o.getInvoiceText());
                    }
                    break;
                case "0":
                    exitSubMenu = true;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1, 2, or 0.");
            }
        }
    }

    private static void placeOrderFlow(K2703387_Customer customer) {
        inventory.viewAllInventory();

        K2703387_OrderBuilder builder = new K2703387_OrderBuilder()
                .setOrderId("ORD-" + (orderCounter))
                .setCustomer(customer);

        Map<String, Double> minOrderValues = new HashMap<>();
        minOrderValues.put("Vegetables", 2000.0);
        minOrderValues.put("Fruits", 2500.0);
        minOrderValues.put("Dairy", 3000.0);
        minOrderValues.put("Household Essentials", 4000.0);

        // ================= SELECT PRODUCTS =================

        while (true) {
            System.out.print("\nEnter Product ID to add (or 'done' to proceed): ");
            String pid = safeReadLine();

            if (pid.equalsIgnoreCase("done")) {
                if (builder.orderedItems.isEmpty()) {
                    System.out.println("Orders must contain at least one product. Please add at least one item.");
                    continue;
                }

                Map<String, Double> categoryTotals = new HashMap<>();

                for (Map.Entry<K2703387_Product, Integer> entry
                        : builder.orderedItems.entrySet()) {
                    K2703387_Product p = entry.getKey();
                    int q = entry.getValue();

                    categoryTotals.put(
                            p.getCategory(),
                            categoryTotals.getOrDefault(p.getCategory(), 0.0)
                                    + (p.getUnitPrice() * q)
                    );
                }

                boolean minOrderMet = true;

                for (Map.Entry<String, Double> entry : minOrderValues.entrySet()) {
                    String cat = entry.getKey();
                    double minVal = entry.getValue();
                    double actualVal = categoryTotals.getOrDefault(cat, 0.0);

                    if (actualVal > 0 && actualVal < minVal) {
                        System.out.printf(
                                "Minimum order value for '%s' is LKR %.2f. Your current total is LKR %.2f.%n",
                                cat, minVal, actualVal
                        );
                        minOrderMet = false;
                    }
                }

                if (!minOrderMet) {
                    System.out.println("Please add more items to meet the minimum order requirements for your selected categories.");
                    continue;
                }

                break;
            }

            K2703387_Product prod = inventory.findById(pid);

            if (prod == null) {
                System.out.println("Invalid Product ID. Please try again.");
                continue;
            }

            System.out.print("Enter Quantity: ");

            try {
                int qty = Integer.parseInt(safeReadLine());

                if (qty <= 0) {
                    System.out.println("Quantity must be greater than zero.");
                    continue;
                }

                double addedCost = prod.getUnitPrice() * qty;
                double currentCatTotal = 0.0;

                for (Map.Entry<K2703387_Product, Integer> entry
                        : builder.orderedItems.entrySet()) {
                    if (entry.getKey().getCategory()
                            .equalsIgnoreCase(prod.getCategory())) {
                        currentCatTotal +=
                                entry.getKey().getUnitPrice() * entry.getValue();
                    }
                }

                double projectedCatTotal = currentCatTotal + addedCost;
                double requiredMin = minOrderValues.getOrDefault(prod.getCategory(), 0.0);

                if (projectedCatTotal < requiredMin) {
                    System.out.printf(
                            "Cannot add item. The total for category '%s' would be LKR %.2f, but the minimum order value is LKR %.2f (Shortfall: LKR %.2f).%n",
                            prod.getCategory(),
                            projectedCatTotal,
                            requiredMin,
                            (requiredMin - projectedCatTotal)
                    );
                    continue;
                }

                builder.addProduct(prod, qty);

                System.out.printf(
                        "Added %s (LKR %.2f each) x%d = LKR %.2f%n",
                        prod.getProductName(),
                        prod.getUnitPrice(),
                        qty,
                        addedCost
                );

            } catch (NumberFormatException nfe) {
                System.out.println("Please enter a valid numeric quantity.");
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }

        // ================= DELIVERY TIME SLOTS =================

        String[] presetSlots = {
                "08:00 AM - 10:00 AM",
                "10:00 AM - 12:00 PM",
                "01:00 PM - 03:00 PM",
                "03:00 PM - 05:00 PM",
                "05:00 PM - 07:00 PM"
        };

        // ================= DELIVERY DATE VALIDATION =================

        while (true) {
            try {
                System.out.print(
                        "\nEnter Delivery Date (YYYY-MM-DD, must be after today "
                        + LocalDate.now() + "): "
                );

                String dateInput = safeReadLine().trim();
                LocalDate date = LocalDate.parse(dateInput);
                LocalDate today = LocalDate.now();

                // Reject past dates
                if (date.isBefore(today)) {
                    System.out.println(
                            "PAST DELIVERY DATE NOT ALLOWED: "
                            + "The delivery date cannot be earlier than today. "
                            + "Please select a future delivery date."
                    );
                    continue;
                }

                // Reject same-day delivery
                if (date.isEqual(today)) {
                    System.out.println(
                            "SAME-DAY DELIVERY NOT ALLOWED: "
                            + "Please select a future delivery date."
                    );
                    continue;
                }

                // ================= CHECK ENTIRE DATE AVAILABILITY =================

                boolean dateAlreadyBooked = false;

                for (K2703387_Order existingOrder : allOrders) {
                    String status = existingOrder.getState().getStatusName();

                    // Cancelled orders do not block the delivery date
                    if (!status.equalsIgnoreCase("Cancelled")) {
                        // Check DATE ONLY, NOT TIME SLOT
                        if (existingOrder.getDeliveryDate().isEqual(date)) {
                            dateAlreadyBooked = true;
                            break;
                        }
                    }
                }

                if (dateAlreadyBooked) {
                    System.out.println("\n==============================================");
                    System.out.println("          DELIVERY DATE ALREADY BOOKED");
                    System.out.println("==============================================");
                    System.out.println("Sorry! The delivery date " + date + " is already booked by another customer.");
                    System.out.println("All delivery time slots for this date are unavailable.");
                    System.out.println("Please select a different delivery date.");
                    System.out.println("==============================================");
                    continue;
                }

                // ================= SELECT DELIVERY TIME SLOT =================

                System.out.println("\n--- Select Delivery Time Slot ---");

                for (int i = 0; i < presetSlots.length; i++) {
                    System.out.println((i + 1) + ". " + presetSlots[i]);
                }

                System.out.print("Choose slot number (1-5): ");
                String slotInput = safeReadLine();
                int slotIndex = Integer.parseInt(slotInput) - 1;

                if (slotIndex < 0 || slotIndex >= presetSlots.length) {
                    System.out.println("Invalid slot selection. Please choose between 1 and 5.");
                    continue;
                }

                String slot = presetSlots[slotIndex];

                // ================= BUILD AND ACCEPT ORDER =================

                builder.setDeliveryDateTime(date, slot);

                K2703387_Order order = builder.build();
                order.computeBill(new K2703387_VegetablePricingStrategy());

                // Add order to system-wide collection
                allOrders.add(order);
                orderCounter++;

                System.out.println("\nOrder successfully placed!");
                break;

            } catch (NumberFormatException | DateTimeParseException e) {
                System.out.println("Invalid input format. Please check your date format (YYYY-MM-DD) and slot number (1-5).");
            } catch (Exception e) {
                System.out.println(e.getMessage());
                System.out.println("Please re-enter your delivery date and time slot.");
            }
        }
    }
}