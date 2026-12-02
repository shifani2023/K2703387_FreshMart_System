import java.util.ArrayList;
import java.util.List;

public class K2703387_InventoryManager {
    private List<K2703387_Product> products = new ArrayList<>();

    public void addProduct(K2703387_Product p) {
        products.add(p);
    }

    public boolean removeProduct(String productId) {
        return products.removeIf(p -> p.getProductId().equalsIgnoreCase(productId));
    }

    public K2703387_Product findById(String productId) {
        for (K2703387_Product p : products) {
            if (p.getProductId().equalsIgnoreCase(productId)) {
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
        if (!found) System.out.println("No products found in this category.");
    }

    public void viewAllInventory() {
        System.out.println("\n--- All FreshMart Products ---");
        for (K2703387_Product p : products) {
            System.out.println(p);
        }
    }
}
