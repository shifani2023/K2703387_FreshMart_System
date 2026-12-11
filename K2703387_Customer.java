
import java.util.ArrayList;
import java.util.List;

public class K2703387_Customer extends K2703387_User
        implements K2703387_OrderObserver {

    private String customerId;
    private String nic;
    private String deliveryAddress;
    private List<K2703387_Order> orderHistory;

    // Constructor
    public K2703387_Customer(
            String customerId,
            String nic,
            String fullName,
            String email,
            String contactNumber,
            String deliveryAddress) {

        // Initialise inherited User attributes
        super(customerId, fullName, email, contactNumber);

        this.customerId = customerId;
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
        this.orderHistory = new ArrayList<>();
    }

    // Observer Pattern: Receive order status notifications
    @Override
    public void update(String message) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("[NOTIFICATION SENT]");
        System.out.println("Customer Name : " + getFullName()
                + " (" + customerId + ")");
        System.out.println("--------------------------------------------------");
        System.out.println(message);
        System.out.println("--------------------------------------------------");
    }

    // Customer Dashboard
    @Override
    public void displayDashboard() {
        System.out.println("\n==========================================");
        System.out.println("  CUSTOMER DASHBOARD: " + getFullName());
        System.out.println("==========================================");
        System.out.println("Customer ID    : " + customerId);
        System.out.println("NIC            : " + nic);
        System.out.println("Contact Number : " + getContactNumber());
        System.out.println("Email          : " + getEmail());
        System.out.println("Delivery Address: " + deliveryAddress);
    }

    // Add order to customer history
    public void addOrder(K2703387_Order order) {
        orderHistory.add(order);
    }

    // Customer-specific getters and setters
    public String getCustomerId() {
        return customerId;
    }

    public String getNic() {
        return nic;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public List<K2703387_Order> getOrderHistory() {
        return orderHistory;
    }
}
