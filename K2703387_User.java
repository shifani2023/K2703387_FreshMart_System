public abstract class K2703387_User {
    private String userId;
    private String fullName;
    private String email;
    private String contactNumber;

    public K2703387_User(String userId, String fullName, String email, String contactNumber) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.contactNumber = contactNumber;
    }

    public abstract void displayDashboard();

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }
}
