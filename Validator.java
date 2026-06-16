package util;

public class Validator {

    // Indian mobile: starts 6-9, exactly 10 digits
    private static final String PHONE_REGEX = "^[6-9]\\d{9}$";
    private static final String NAME_REGEX  = "^[A-Za-z ]{2,50}$";

    public static boolean isValidPhone(String phone) {
        return phone != null && phone.trim().matches(PHONE_REGEX);
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().matches(NAME_REGEX);
    }

    public static boolean isValidAge(String ageStr) {
        try {
            int age = Integer.parseInt(ageStr.trim());
            return age >= 10 && age <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Returns null if valid, error message if invalid
    public static String getPhoneError(String phone) {
        if (phone == null || phone.trim().isEmpty())
            return "Phone number cannot be empty.";
        if (!phone.trim().matches("\\d+"))
            return "Phone number must contain digits only.";
        if (phone.trim().length() != 10)
            return "Phone number must be exactly 10 digits.";
        if (!phone.trim().matches(PHONE_REGEX))
            return "Phone must start with 6, 7, 8, or 9.";
        return null;
    }

    public static String getNameError(String name) {
        if (name == null || name.trim().isEmpty())
            return "Name cannot be empty.";
        if (name.trim().length() < 2)
            return "Name must be at least 2 characters.";
        if (!name.trim().matches(NAME_REGEX))
            return "Name can only contain letters and spaces.";
        return null;
    }

    public static String getAgeError(String ageStr) {
        if (ageStr == null || ageStr.trim().isEmpty())
            return "Age cannot be empty.";
        try {
            int age = Integer.parseInt(ageStr.trim());
            if (age < 10)  return "Age must be at least 10.";
            if (age > 100) return "Age must be 100 or below.";
        } catch (NumberFormatException e) {
            return "Age must be a valid number.";
        }
        return null;
    }
}
