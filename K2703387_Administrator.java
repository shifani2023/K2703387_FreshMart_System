public class K2703387_Administrator extends K2703387_User {
    public K2703387_Administrator(String userId, String fullName, String email, String contactNumber) {
        super(userId, fullName, email, contactNumber);
    }

    @Override
    public void displayDashboard() {
        System.out.println("\n==========================================");
        System.out.println("  ADMINISTRATOR DASHBOARD: " + getFullName());
        System.out.println("==========================================");
    }
}
