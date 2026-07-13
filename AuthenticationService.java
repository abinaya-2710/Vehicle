import java.util.HashMap;
import java.util.Map;

public class AuthenticationService {
    private Map<String, User> userMap;
    private User currentUser;
    private int renterCount;

    public AuthenticationService() {
        this.userMap = new HashMap<>();
        this.currentUser = null;
        this.renterCount = 0;
        initializeDefaultAdmin();
    }

    private void initializeDefaultAdmin() {
        Admin defaultAdmin = new Admin("A001", "System Administrator", "admin@rental.com", "Admin@123");
        userMap.put(defaultAdmin.getEmail().toLowerCase(), defaultAdmin);
    }

    public boolean registerRenter(String name, String email, String password) {
        if (!ValidationUtil.isValidEmail(email)) {
            System.out.println("[ERROR] Invalid email format.");
            return false;
        }
        if (!ValidationUtil.isValidPassword(password)) {
            System.out.println("[ERROR] Password must be at least 6 characters and contain both letters and numbers.");
            return false;
        }
        if (userMap.containsKey(email.toLowerCase())) {
            System.out.println("[ERROR] A user with this email already exists.");
            return false;
        }

        renterCount++;
        String id = "R" + String.format("%03d", renterCount);
        Renter renter = new Renter(id, name, email, password);
        userMap.put(email.toLowerCase(), renter);
        System.out.println("[SUCCESS] Renter registered successfully! Your ID is " + id);
        return true;
    }

    public boolean login(String email, String password) {
        if (currentUser != null) {
            System.out.println("[WARNING] A session is already active. Please logout first.");
            return false;
        }

        User user = userMap.get(email.toLowerCase());
        if (user == null || !user.getPassword().equals(password)) {
            System.out.println("[ERROR] Invalid email or password.");
            return false;
        }

        currentUser = user;
        System.out.println("[SUCCESS] Login successful! Welcome, " + user.getName() + " (" + user.getRole() + ")");
        return true;
    }

    public void logout() {
        if (currentUser == null) {
            System.out.println("[WARNING] No user is currently logged in.");
            return;
        }
        System.out.println("[SUCCESS] Logged out successfully. Goodbye, " + currentUser.getName() + "!");
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdminLoggedIn() {
        return currentUser != null && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    public boolean isRenterLoggedIn() {
        return currentUser != null && "RENTER".equalsIgnoreCase(currentUser.getRole());
    }

    // Helper method to retrieve a user by email (for admin inspection or reports)
    public Map<String, User> getAllUsers() {
        return userMap;
    }
}
