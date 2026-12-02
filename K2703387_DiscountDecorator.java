public class K2703387_DiscountDecorator extends K2703387_BillDecorator {
    private double discountAmount;

    public K2703387_DiscountDecorator(K2703387_BillComponent wrappee, double discountAmount) {
        super(wrappee);
        this.discountAmount = discountAmount;
    }

    @Override
    public double getCost() { return wrappee.getCost() - discountAmount; }

    @Override
    public String getDescription() {
        return wrappee.getDescription() + String.format("\nDiscount Applied:      -LKR %10.2f", discountAmount);
    }
}
