
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class K2703387_Order {

    private String orderId;
    private K2703387_Customer customer;
    private Map<K2703387_Product, Integer> orderedItems;
    private LocalDate deliveryDate;
    private K2703387_OrderState state;
    private String timeSlot;

    private List<K2703387_OrderObserver> observers;

    private String invoiceText;
    private double finalPayableAmount;

    // Prevent restoring stock more than once
    private boolean stockRestored = false;

    public K2703387_Order(K2703387_OrderBuilder builder) {

        this.orderId = builder.orderId;
        this.customer = builder.customer;
        this.orderedItems = builder.orderedItems;
        this.deliveryDate = builder.deliveryDate;
        this.timeSlot = builder.timeSlot;

        this.state = new K2703387_PlacedState();

        this.observers = new ArrayList<>();

        // Register customer as an observer
        addObserver(customer);

        // Add order to customer history only once
        if (customer != null) {
            customer.addOrder(this);
        }

        // Notify customer when order is placed
        StringBuilder details = new StringBuilder();

        details.append("Your order #")
                .append(orderId)
                .append(" has been successfully PLACED and registered.\n");

        details.append("Delivery Date     : ")
                .append(deliveryDate).append("\n");

        details.append("Time Slot         : ")
                .append(timeSlot).append("\n");

        details.append("Delivery Address  : ")
                .append(customer.getDeliveryAddress()).append("\n");

        details.append("Items Ordered     :\n");

        for (Map.Entry<K2703387_Product, Integer> entry
                : orderedItems.entrySet()) {

            details.append(" - ")
                    .append(entry.getKey().getProductName())
                    .append(" (Qty: ")
                    .append(entry.getValue())
                    .append(")\n");
        }

        notifyObservers(details.toString());
    }

    // ================= OBSERVER PATTERN =================

    public void addObserver(K2703387_OrderObserver observer) {

        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(K2703387_OrderObserver observer) {
        observers.remove(observer);
    }

    public void notifyObservers(String message) {

        for (K2703387_OrderObserver observer : observers) {
            observer.update(message);
        }
    }

    // ================= ORDER STATUS =================

    public void nextState() {
        state.next(this);
    }

    public void cancelOrder() {
        state.cancel(this);
    }

    public void setState(K2703387_OrderState newState) {

        String oldStatus = (state != null)
                ? state.getStatusName() : "None";

        this.state = newState;

        String newStatus = (state != null)
                ? state.getStatusName() : "None";

        // Notify observers when status changes
        if (!oldStatus.equalsIgnoreCase(newStatus)) {

            notifyObservers(
                    "ORDER STATUS UPDATE\n" +
                    "Order ID          : " + orderId +
                    "\nPrevious Status   : " + oldStatus +
                    "\nNew Status        : " + newStatus
            );
        }
    }

    public String getStatus() {

        return (state != null)
                ? state.getStatusName() : "Unknown";
    }

    // ================= RESTORE STOCK AFTER CANCELLATION =================

    public void restoreStockAfterCancellation() {

        // Do not restore stock more than once
        if (stockRestored) {
            return;
        }

        // Restore only if order is successfully cancelled
        if (!getStatus().equalsIgnoreCase("Cancelled")) {
            return;
        }

        for (Map.Entry<K2703387_Product, Integer> entry
                : orderedItems.entrySet()) {

            K2703387_Product product = entry.getKey();
            int quantity = entry.getValue();

            product.setStockQuantity(
                    product.getStockQuantity() + quantity
            );
        }

        stockRestored = true;

        System.out.println(
                "Stock quantities have been successfully restored to inventory."
        );
    }

    // ================= PRICING STRATEGY =================

    private K2703387_PricingStrategy resolveStrategy(
            String category) {

        switch (category.toLowerCase()) {

            case "vegetables":
                return new K2703387_VegetablePricingStrategy();

            case "fruits":
                return new K2703387_FruitPricingStrategy();

            case "dairy":
                return new K2703387_DairyPricingStrategy();

            default:
                return new K2703387_HouseholdPricingStrategy();
        }
    }

    // ================= BILL CALCULATION =================

    public void computeBill(
            K2703387_PricingStrategy defaultStrategy) {

        double productTotal = 0.0;
        double maxDeliveryFee = 0.0;

        // Calculate product total and highest delivery fee
        for (Map.Entry<K2703387_Product, Integer> entry
                : orderedItems.entrySet()) {

            K2703387_Product product = entry.getKey();
            int quantity = entry.getValue();

            double lineTotal =
                    product.getUnitPrice() * quantity;

            productTotal += lineTotal;

            K2703387_PricingStrategy strategy =
                    resolveStrategy(product.getCategory());

            if (strategy.getDeliveryFee() > maxDeliveryFee) {
                maxDeliveryFee = strategy.getDeliveryFee();
            }
        }

        // Base bill
        K2703387_BillComponent bill =
                new K2703387_BaseBill(productTotal);

        double totalDiscountApplied = 0.0;
        double totalTaxAdded = 0.0;

        // Detailed invoice product information
        StringBuilder itemizedDetails = new StringBuilder();

        // Aligned invoice table headings
        itemizedDetails.append(
                String.format(
                        "%-10s %-22s %-16s %15s %6s %18s %18s %18s%n",
                        "ID",
                        "Product Name",
                        "Category",
                        "Price",
                        "Qty",
                        "Line Total",
                        "Discount",
                        "Tax Added"
                )
        );

        itemizedDetails.append(
                "----------------------------------------------------------------------------------------------------------------------------------\n"
        );

        // Calculate category-specific discounts and taxes
        for (Map.Entry<K2703387_Product, Integer> entry
                : orderedItems.entrySet()) {

            K2703387_Product product = entry.getKey();
            int quantity = entry.getValue();

            double lineTotal =
                    product.getUnitPrice() * quantity;

            K2703387_PricingStrategy strategy =
                    resolveStrategy(product.getCategory());

            // Discount applies when total product value exceeds 10,000
            double itemDiscount = (productTotal > 10000.0)
                    ? strategy.calculateDiscount(lineTotal)
                    : 0.0;

            // Calculate tax after discount
            double taxableAmount = lineTotal - itemDiscount;

            double itemTax =
                    strategy.calculateTax(taxableAmount);

            totalDiscountApplied += itemDiscount;
            totalTaxAdded += itemTax;

            // Prepare aligned product information
            String productName = product.getProductName().length() > 21
                    ? product.getProductName().substring(0, 21)
                    : product.getProductName();

            String category = product.getCategory().length() > 15
                    ? product.getCategory().substring(0, 15)
                    : product.getCategory();

            String priceText = String.format(
                    "LKR %,.2f", product.getUnitPrice()
            );

            String lineTotalText = String.format(
                    "LKR %,.2f", lineTotal
            );

            String discountText = String.format(
                    "-LKR %,.2f", itemDiscount
            );

            String taxText = String.format(
                    "+LKR %,.2f", itemTax
            );

            // Display product information in aligned columns
            itemizedDetails.append(
                    String.format(
                            "%-10s %-22s %-16s %15s %6d %18s %18s %18s%n",

                            product.getProductId(),
                            productName,
                            category,
                            priceText,
                            quantity,
                            lineTotalText,
                            discountText,
                            taxText
                    )
            );
        }

        // Apply discount decorator
        if (totalDiscountApplied > 0) {

            bill = new K2703387_DiscountDecorator(
                    bill,
                    totalDiscountApplied
            );
        }

        // Apply delivery fee decorator
        // One category: its corresponding delivery fee.
        // Multiple categories: highest applicable fee, charged once.
        bill = new K2703387_DeliveryFeeDecorator(
                bill,
                maxDeliveryFee
        );

        // Apply tax decorator
        bill = new K2703387_TaxDecorator(
                bill,
                totalTaxAdded
        );

        finalPayableAmount = bill.getCost();

        // ================= INVOICE =================

        StringBuilder invoice = new StringBuilder();

        invoice.append(
                "\n========================================================================================================================\n"
        );

        invoice.append(
                "                                            FRESHMART GROCERY DELIVERY SYSTEM                                           \n"
        );

        invoice.append(
                "                                                         INVOICE                                                      \n"
        );

        invoice.append(
                "========================================================================================================================\n"
        );

        invoice.append("Order ID          : ")
                .append(orderId).append("\n");

        invoice.append("Order Status      : ")
                .append(getStatus()).append("\n");

        
        invoice.append("Customer ID       : ")
                .append(customer.getCustomerId())
                .append("\n");

        invoice.append("Customer Name     : ")
                .append(customer.getFullName())
                .append(" (NIC: ")
                .append(customer.getNic())
                .append(")\n");


        invoice.append("Contact & Email   : ")
                .append(customer.getContactNumber())
                .append(" | ")
                .append(customer.getEmail())
                .append("\n");

        invoice.append("Delivery Address  : ")
                .append(customer.getDeliveryAddress())
                .append("\n");

        invoice.append("Delivery Schedule : ")
                .append(deliveryDate)
                .append(" [")
                .append(timeSlot)
                .append("]\n");

        invoice.append(
                "----------------------------------------------------------------------------------------------------------------------------------\n"
        );

        invoice.append(itemizedDetails.toString());

        invoice.append(
                "----------------------------------------------------------------------------------------------------------------------------------\n"
        );

        invoice.append(bill.getDescription()).append("\n");

        invoice.append(
                "========================================================================================================================\n"
        );

        invoice.append(
                String.format(
                        "FINAL PAYABLE AMOUNT                                                                     : LKR %12.2f\n",
                        finalPayableAmount
                )
        );

        invoice.append(
                "========================================================================================================================\n"
        );

        invoiceText = invoice.toString();

        System.out.println(invoiceText);
    }

    // ================= GETTERS =================

    public String getOrderId() {
        return orderId;
    }

    public K2703387_OrderState getState() {
        return state;
    }

    public String getInvoiceText() {
        return invoiceText;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public K2703387_Customer getCustomer() {
        return customer;
    }

    public Map<K2703387_Product, Integer> getOrderedItems() {
        return orderedItems;
    }

    public double getFinalPayableAmount() {
        return finalPayableAmount;
    }
}
