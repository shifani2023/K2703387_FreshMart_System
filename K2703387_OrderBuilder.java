
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class K2703387_OrderBuilder {

    String orderId;
    K2703387_Customer customer;

    Map<K2703387_Product, Integer> orderedItems =
            new LinkedHashMap<>();

    LocalDate deliveryDate;
    String timeSlot;

    public K2703387_OrderBuilder setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public K2703387_OrderBuilder setCustomer(K2703387_Customer customer) {
        this.customer = customer;
        return this;
    }

    // ================= ADD PRODUCT =================

    public K2703387_OrderBuilder addProduct(
            K2703387_Product product, int quantity) {

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product cannot be null.");
        }

        if (!product.getStockStatus().equalsIgnoreCase("In Stock")) {
            throw new IllegalArgumentException(
                    "RULE VIOLATION: Product '" +
                    product.getProductName() +
                    "' cannot be ordered because its status is '" +
                    product.getStockStatus() +
                    "' (Must be 'In Stock').");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "RULE VIOLATION: Invalid quantity requested for " +
                    product.getProductName() +
                    ". Quantity must be greater than zero.");
        }

        // Check previously added quantity
        int existingQuantity =
                orderedItems.getOrDefault(product, 0);

        // Calculate combined quantity
        int totalQuantity = existingQuantity + quantity;

        // Validate combined quantity against available stock
        if (totalQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                    "RULE VIOLATION: Insufficient stock for " +
                    product.getProductName() + ". " +
                    "Available Stock: " + product.getStockQuantity() +
                    " units. Already Added: " + existingQuantity +
                    " units. Additional Requested: " + quantity +
                    " units. Total Requested: " + totalQuantity +
                    " units.");
        }

        // Add product with updated total quantity
        orderedItems.put(product, totalQuantity);

        return this;
    }


    // ================= DELIVERY DATE AND TIME =================

    public K2703387_OrderBuilder setDeliveryDateTime(
            LocalDate deliveryDate, String timeSlot) {

        LocalDate today = LocalDate.now();

        if (deliveryDate == null) {
            throw new IllegalArgumentException(
                "INVALID DELIVERY DATE: Please enter a valid date."
            );
        }

        if (deliveryDate.isBefore(today)) {
            throw new IllegalArgumentException(
                "PAST DELIVERY DATE NOT ALLOWED: "
                + "The delivery date cannot be earlier than today. "
                + "Please select a future delivery date."
            );
        }

        if (deliveryDate.isEqual(today)) {
            throw new IllegalArgumentException(
                "SAME-DAY DELIVERY NOT ALLOWED: "
                + "Please select a future delivery date."
            );
        }

        if (timeSlot == null || timeSlot.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "RULE VIOLATION: Delivery time slot must be selected."
            );
        }

        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;

        return this;
    }


    // ================= BUILD ORDER =================

    public K2703387_Order build() {

        if (customer == null) {
            throw new IllegalStateException(
                    "RULE VIOLATION: Customer is required.");
        }

        if (orderedItems.isEmpty()) {
            throw new IllegalStateException(
                    "RULE VIOLATION: Orders must contain at least one product.");
        }

        if (deliveryDate == null || timeSlot == null) {
            throw new IllegalStateException(
                    "RULE VIOLATION: Delivery date and time slot are required.");
        }

        // Minimum order values for each category
        Map<String, Double> minimumOrderValues =
                new LinkedHashMap<>();

        minimumOrderValues.put("vegetables", 2000.0);
        minimumOrderValues.put("fruits", 2500.0);
        minimumOrderValues.put("dairy", 3000.0);
        minimumOrderValues.put("household essentials", 4000.0);

        // Calculate separate totals for each category
        Map<String, Double> categoryTotals =
                new LinkedHashMap<>();

        for (Map.Entry<K2703387_Product, Integer> entry
                : orderedItems.entrySet()) {

            K2703387_Product product = entry.getKey();

            String category =
                    product.getCategory().toLowerCase().trim();

            double lineTotal =
                    product.getUnitPrice() * entry.getValue();

            categoryTotals.put(
                    category,
                    categoryTotals.getOrDefault(category, 0.0)
                            + lineTotal
            );
        }

        // Validate minimum order value for every selected category
        for (Map.Entry<String, Double> entry
                : categoryTotals.entrySet()) {

            String category = entry.getKey();
            double categoryTotal = entry.getValue();

            Double minimumValue =
                    minimumOrderValues.get(category);

            if (minimumValue == null) {
                throw new IllegalStateException(
                        "RULE VIOLATION: Invalid product category: "
                                + category);
            }

            if (categoryTotal < minimumValue) {
                throw new IllegalStateException(
                        String.format(
                                "RULE VIOLATION: Minimum order value for %s is LKR %.2f. Current value: LKR %.2f.",
                                category,
                                minimumValue,
                                categoryTotal
                        )
                );
            }
        }

        // Validate all stock quantities before deducting anything
        for (Map.Entry<K2703387_Product, Integer> entry
                : orderedItems.entrySet()) {

            K2703387_Product product = entry.getKey();
            int quantity = entry.getValue();

            if (!product.getStockStatus()
                    .equalsIgnoreCase("In Stock")) {

                throw new IllegalStateException(
                        "Product " + product.getProductName()
                                + " is no longer In Stock.");
            }

            if (quantity <= 0) {
                throw new IllegalStateException(
                        "RULE VIOLATION: Invalid quantity for "
                                + product.getProductName() +
                                ". Quantity must be greater than zero.");
            }

            if (quantity > product.getStockQuantity()) {
                throw new IllegalStateException(
                        "RULE VIOLATION: Insufficient stock for " +
                        product.getProductName() + ". " +
                        "Available Stock: " + product.getStockQuantity() +
                        " units. Requested Quantity: " + quantity +
                        " units.");
            }
        }

        // Deduct stock only after all validations pass
        for (Map.Entry<K2703387_Product, Integer> entry
                : orderedItems.entrySet()) {

            K2703387_Product product = entry.getKey();

            product.setStockQuantity(
                    product.getStockQuantity() - entry.getValue()
            );
        }

        return new K2703387_Order(this);
    }
}
