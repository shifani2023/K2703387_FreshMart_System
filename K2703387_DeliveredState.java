public class K2703387_DeliveredState implements K2703387_OrderState {
    @Override
    public void next(K2703387_Order order) {
        System.out.println("Order #" + order.getOrderId() + " is already Delivered.");
    }
    @Override
    public void cancel(K2703387_Order order) {
        System.out.println("RULE VIOLATION: Cannot cancel an already Delivered order.");
    }
    @Override
    public String getStatusName() { return "Delivered"; }
}
