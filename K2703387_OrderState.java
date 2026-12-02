public interface K2703387_OrderState {
    void next(K2703387_Order order);
    void cancel(K2703387_Order order);
    String getStatusName();
}