public class K2703387_Product {
    private String productId;
    private String category;
    private String productName;
    private double unitPrice;
    private int stockQuantity;
    private String stockStatus; // "In Stock", "Low Stock", "Out of Stock"

    public K2703387_Product(String productId, String productName, String category, double unitPrice, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        setStockQuantity(stockQuantity);
    }

    public String getProductId() { return productId; }

    public void setProductId(String productId) {
        this.productId = productId;
    }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
    public int getStockQuantity() { return stockQuantity; }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        if (stockQuantity <= 0) {
            this.stockStatus = "Out of Stock";
        } else if (stockQuantity <= 5) {
            this.stockStatus = "Low Stock";
        } else {
            this.stockStatus = "In Stock";
        }
    }

    public String getStockStatus() { return stockStatus; }
    public void setStockStatus(String stockStatus) { this.stockStatus = stockStatus; }

    @Override
    public String toString() {
        return String.format("%-6s | %-25s | %-20s | LKR %8.2f | Qty: %-3d | %s",
                productId, productName, category, unitPrice, stockQuantity, stockStatus);
    }
}
