public interface K2703387_PricingStrategy {
    double calculateDiscount(double productTotal);
    double getDeliveryFee();
    double calculateTax(double amount);
    double getMinOrderValue();
}
