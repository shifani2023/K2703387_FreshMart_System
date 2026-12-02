public class K2703387_DairyPricingStrategy implements K2703387_PricingStrategy {
    @Override
    public double calculateDiscount(double productTotal) {
        return productTotal > 10000 ? productTotal * 0.08 : 0.0;
    }
    @Override
    public double getDeliveryFee() { return 400.0; }
    @Override
    public double calculateTax(double amount) { return amount * 0.08; }
    @Override
    public double getMinOrderValue() { return 3000.0; }
}
