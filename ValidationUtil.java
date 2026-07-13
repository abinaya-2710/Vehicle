import java.util.regex.Pattern;

public class ValidationUtil {
    // Regex for basic email format validation
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    // Regex for Indian standard number plate format (e.g. TN01AB1234)
    // Matches 2 letters, 2 digits, 1 or 2 letters, and 4 digits
    private static final String NUMBER_PLATE_REGEX = "^[A-Z]{2}\\d{2}[A-Z]{1,2}\\d{4}$";
    private static final Pattern NUMBER_PLATE_PATTERN = Pattern.compile(NUMBER_PLATE_REGEX);

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
            if (hasLetter && hasDigit) return true;
        }
        return false;
    }

    public static boolean isValidNumberPlate(String numberPlate) {
        if (numberPlate == null) return false;
        // Strip out any whitespaces or dashes for standard comparison
        String normalized = numberPlate.replaceAll("[\\s-]", "").toUpperCase();
        return NUMBER_PLATE_PATTERN.matcher(normalized).matches();
    }
}
