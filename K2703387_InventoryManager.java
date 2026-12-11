
import java.util.ArrayList;
import java.util.List;

public class K2703387_InventoryManager {

    private List<K2703387_Product> products = new ArrayList<>();

    // Add product only if Product ID is unique
    public boolean addProduct(K2703387_Product p) {

        if (p == null || p.getProductId() == null
                || p.getProductId().trim().isEmpty()) {
            System.out.println("INVALID PRODUCT ID.");
            return false;
        }

        if (findById(p.getProductId()) != null) {
            System.out.println(
                "DUPLICATE PRODUCT ID: " + p.getProductId()
                + " already exists. Please use another Product ID."
            );
            return false;
        }

        products.add(p);
        return true;
    }

    // Update Product ID without allowing duplicates
    public boolean updateProductId(String currentId, String newId) {

        K2703387_Product product = findById(currentId);

        if (product == null) {
            System.out.println("Product not found.");
            return false;
        }

        if (newId == null || newId.trim().isEmpty()) {
            System.out.println("INVALID PRODUCT ID.");
            return false;
        }

        newId = newId.trim();

        K2703387_Product existing = findById(newId);

        if (existing != null && existing != product) {
            System.out.println(
                "DUPLICATE PRODUCT ID: " + newId
                + " already belongs to another product."
            );
            return false;
        }

        product.setProductId(newId);

        System.out.println("Product ID updated successfully.");
        return true;
    }

    // Remove only the matching product
    public boolean removeProduct(String productId) {

        K2703387_Product product = findById(productId);

        if (product == null) {
            return false;
        }

        products.remove(product);
        return true;
    }

    // Find product using ID (case-insensitive)
    public K2703387_Product findById(String productId) {

        if (productId == null) {
            return null;
        }

        for (K2703387_Product p : products) {

            if (p.getProductId().equalsIgnoreCase(productId.trim())) {
                return p;
            }
        }

        return null;
    }

    public List<K2703387_Product> searchProducts(String keyword) {

        List<K2703387_Product> results = new ArrayList<>();

        String query = keyword.toLowerCase();

        for (K2703387_Product p : products) {

            if (p.getProductId().toLowerCase().contains(query) ||
                p.getProductName().toLowerCase().contains(query)) {

                results.add(p);
            }
        }

        return results;
    }

    public void viewInventoryByCategory(String category) {

        System.out.println("\n--- Products in Category: " + category + " ---");

        boolean found = false;

        for (K2703387_Product p : products) {

            if (p.getCategory().equalsIgnoreCase(category)) {

                System.out.println(p);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No products found in this category.");
        }
    }

    public void viewAllInventory() {

        System.out.println("\n--- All FreshMart Products ---");

        for (K2703387_Product p : products) {
            System.out.println(p);
        }
    }
}
