public class K2703387_DeliveryFeeDecorator extends K2703387_BillDecorator {
    private double deliveryFee;

    public K2703387_DeliveryFeeDecorator(K2703387_BillComponent wrappee, double deliveryFee) {
        super(wrappee);
        this.deliveryFee = deliveryFee;
    }

    @Override
    public double getCost() { return wrappee.getCost() + deliveryFee; }

    @Override
    public String getDescription() {
        return wrappee.getDescription() + String.format("\nDelivery Fee:          +LKR %10.2f", deliveryFee);
    }
}
