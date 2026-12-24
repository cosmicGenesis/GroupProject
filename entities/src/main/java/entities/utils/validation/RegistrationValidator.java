package entities.utils.validation;

import entities.utils.communication.payloads.requests.RegisterRequest;
import entities.utils.communication.payloads.requests.RegisterSupplierRequest;
import entities.utils.communication.payloads.requests.UpdateProfileRequest;

/**
 * Registration and profile rules, shared by the client (quick feedback) and the server (enforcement).
 * Every validate method returns an error message, or null if the input is valid.
 */
public class RegistrationValidator {
    public static final int USERNAME_MIN = 4;
    public static final int USERNAME_MAX = 30;
    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 64;
    public static final int FULL_NAME_MAX = 100;
    public static final int DETAILS_MAX = 255; // size of the suppliers.details column

    private RegistrationValidator() {
    }

    // the form in which text fields are checked and saved, not for passwords
    public static String normalize(String text) {
        return text == null ? "" : text.trim();
    }

    public static String validate(RegisterRequest request) {
        if (request == null) {
            return "Registration details are missing";
        }
        String error = validateUsername(request.getUsername());
        if (error == null) {
            error = validatePassword(request.getPassword());
        }
        if (error == null) {
            error = validateFullName(request.getFullName());
        }
        if (error == null && request instanceof RegisterSupplierRequest) {
            error = validateDetails(((RegisterSupplierRequest) request).getDetails());
        }
        return error;
    }

    public static String validate(UpdateProfileRequest request) {
        if (request == null) {
            return "Profile details are missing";
        }
        String error = validateFullName(request.getFullName());
        return error != null ? error : validateDetails(request.getDetails());
    }

    public static String validateUsername(String username) {
        String value = normalize(username);
        if (value.isEmpty()) {
            return "Username is required";
        }
        if (value.length() < USERNAME_MIN || value.length() > USERNAME_MAX) {
            return "Username must be " + USERNAME_MIN + "-" + USERNAME_MAX + " characters long";
        }
        if (!value.matches("[A-Za-z0-9_.]+")) {
            return "Username may contain only English letters, digits, '_' and '.'";
        }
        return null;
    }

    public static String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required";
        }
        if (password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX) {
            return "Password must be " + PASSWORD_MIN + "-" + PASSWORD_MAX + " characters long";
        }
        return null;
    }

    public static String validateFullName(String fullName) {
        return validateText(fullName, "Full name", FULL_NAME_MAX);
    }

    public static String validateDetails(String details) {
        return validateText(details, "Supplier details", DETAILS_MAX);
    }

    //helper funcs
    private static String validateText(String text, String fieldName, int maxLength) {
        String value = normalize(text);
        if (value.isEmpty()) {
            return fieldName + (fieldName.endsWith("s") ? " are required" : " is required");
        }
        if (value.length() > maxLength) {
            return fieldName + " can't be longer than " + maxLength + " characters";
        }
        return null;
    }
}
