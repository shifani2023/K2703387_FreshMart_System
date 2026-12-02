public class K2703387_HouseholdPricingStrategy implements K2703387_PricingStrategy {
    @Override
    public double calculateDiscount(double productTotal) {
        return productTotal > 10000 ? productTotal * 0.10 : 0.0;
    }
    @Override
    public double getDeliveryFee() { return 500.0; }
    @Override
    public double calculateTax(double amount) { return amount * 0.10; }
    @Override
    public double getMinOrderValue() { return 4000.0; }
}
