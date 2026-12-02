import java.util.ArrayList;
import java.util.List;

public class K2703387_Customer implements K2703387_OrderObserver {
    private String customerId;
    private String nic;
    private String fullName;
    private String email;
    private String contactNumber;
    private String deliveryAddress;
    private List<K2703387_Order> orderHistory;

    public K2703387_Customer(String customerId, String nic, String fullName, String email, String contactNumber, String deliveryAddress) {
        this.customerId = customerId;
        this.nic = nic;
        this.fullName = fullName;
        this.email = email;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.orderHistory = new ArrayList<>();
    }

    @Override
    public void update(String message) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("[ADMIN NOTIFICATION SENT TO RELEVANT CUSTOMER]");
        System.out.println("Customer Name : " + fullName + " (" + customerId + ")");
        System.out.println("--------------------------------------------------");
        System.out.println(message);
        System.out.println("--------------------------------------------------");
    }

    public void displayDashboard() {
        System.out.println("\n==========================================");
        System.out.println("  CUSTOMER DASHBOARD: " + fullName);
        System.out.println("==========================================");
        System.out.println("Customer ID    : " + customerId);
        System.out.println("NIC            : " + nic);
        System.out.println("Contact Number : " + contactNumber);
        System.out.println("Email          : " + email);
        System.out.println("Delivery Address: " + deliveryAddress);
    }

    public void addOrder(K2703387_Order order) {
        orderHistory.add(order);
    }

    // Getters and Setters
    public String getCustomerId() { return customerId; }
    public String getNic() { return nic; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public List<K2703387_Order> getOrderHistory() { return orderHistory; }
}