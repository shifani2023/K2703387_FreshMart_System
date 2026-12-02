public abstract class K2703387_BillDecorator implements K2703387_BillComponent {
    protected K2703387_BillComponent wrappee;

    public K2703387_BillDecorator(K2703387_BillComponent wrappee) {
        this.wrappee = wrappee;
    }

    @Override
    public double getCost() { return wrappee.getCost(); }

    @Override
    public String getDescription() { return wrappee.getDescription(); }
}
