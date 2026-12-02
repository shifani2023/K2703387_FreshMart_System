public class K2703387_OutForDeliveryState implements K2703387_OrderState {
    @Override
    public void next(K2703387_Order order) {
        order.setState(new K2703387_DeliveredState());
        order.notifyObservers("Order #" + order.getOrderId() + " has been Delivered!");
    }
    @Override
    public void cancel(K2703387_Order order) {
        System.out.println("RULE VIOLATION: Order #" + order.getOrderId() + " cannot be cancelled once Out for Delivery!");
    }
    @Override
    public String getStatusName() { return "Out for Delivery"; }
}
