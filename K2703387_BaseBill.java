public class K2703387_BaseBill implements K2703387_BillComponent {
    private double productTotal;

    public K2703387_BaseBill(double productTotal) {
        this.productTotal = productTotal;
    }

    @Override
    public double getCost() { return productTotal; }

    @Override
    public String getDescription() {
        return String.format("Product Total:          LKR %10.2f", productTotal);
    }
}
