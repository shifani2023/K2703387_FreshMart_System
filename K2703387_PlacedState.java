
public class K2703387_PlacedState implements K2703387_OrderState {

    @Override
    public void next(K2703387_Order order) {

        order.setState(new K2703387_OutForDeliveryState());

        order.notifyObservers(
                "Order #" + order.getOrderId() +
                " status changed to: Out for Delivery."
        );
    }

    @Override
    public void cancel(K2703387_Order order) {

        // Change the order status to Cancelled
        // setState() automatically notifies the customer
        order.setState(new K2703387_CancelledState());

        // Restore product quantities to inventory
        order.restoreStockAfterCancellation();
    }

    @Override
    public String getStatusName() {
        return "Placed";
    }
}
