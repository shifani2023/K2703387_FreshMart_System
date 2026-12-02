public class K2703387_CancelledState implements K2703387_OrderState {
    @Override
    public void next(K2703387_Order order) {
        System.out.println("Cannot advance a Cancelled order.");
    }
    @Override
    public void cancel(K2703387_Order order) {
        System.out.println("Order #" + order.getOrderId() + " is already Cancelled.");
    }
    @Override
    public String getStatusName() { return "Cancelled"; }
}
