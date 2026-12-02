public class K2703387_TaxDecorator extends K2703387_BillDecorator {
    private double taxAmount;

    public K2703387_TaxDecorator(K2703387_BillComponent wrappee, double taxAmount) {
        super(wrappee);
        this.taxAmount = taxAmount;
    }

    @Override
    public double getCost() { return wrappee.getCost() + taxAmount; }

    @Override
    public String getDescription() {
        return wrappee.getDescription() + String.format("\nTax Added:             +LKR %10.2f", taxAmount);
    }
}
