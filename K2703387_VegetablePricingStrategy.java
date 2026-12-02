public class K2703387_VegetablePricingStrategy implements K2703387_PricingStrategy {
    @Override
    public double calculateDiscount(double productTotal) {
        return productTotal > 10000 ? productTotal * 0.05 : 0.0;
    }
    @Override
    public double getDeliveryFee() { return 300.0; }
    @Override
    public double calculateTax(double amount) { return amount * 0.05; }
    @Override
    public double getMinOrderValue() { return 2000.0; }
}
