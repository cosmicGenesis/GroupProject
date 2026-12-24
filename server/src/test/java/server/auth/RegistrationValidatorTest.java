package server.auth;

import entities.utils.communication.payloads.requests.RegisterClientRequest;
import entities.utils.communication.payloads.requests.RegisterRequest;
import entities.utils.communication.payloads.requests.RegisterSupplierRequest;
import entities.utils.communication.payloads.requests.UpdateProfileRequest;
import org.junit.Test;

import static entities.utils.validation.RegistrationValidator.*;
import static org.junit.Assert.*;

// lives in the server module because entities has no JUnit dependency
public class RegistrationValidatorTest {

    @Test
    public void usernameRules() {
        assertNull(validateUsername(repeat(4)));
        assertNull(validateUsername(repeat(30)));
        assertNull(validateUsername("  Dana_1.x  "));
        for (String invalid : new String[]{null, "", "   ", repeat(3), repeat(31), " abc ", "dana test", "dana-1", "דנהדנה", "dana$"}) {
            assertNotNull("accepted: " + invalid, validateUsername(invalid));
        }
    }

    @Test
    public void passwordRules() {
        assertNull(validatePassword(repeat(8)));
        assertNull(validatePassword(repeat(64)));
        // spaces are part of the password
        assertNull(validatePassword(" abcdef "));
        for (String invalid : new String[]{null, "", repeat(7), repeat(65)}) {
            assertNotNull("accepted: " + invalid, validatePassword(invalid));
        }
    }

    @Test
    public void fullNameAndDetailsRules() {
        assertNull(validateFullName("דנה כהן"));
        assertNull(validateFullName(" " + repeat(100) + " "));
        assertNotNull(validateFullName(null));
        assertNotNull(validateFullName("  "));
        assertNotNull(validateFullName(repeat(101)));

        assertNull(validateDetails(repeat(255)));
        assertNotNull(validateDetails(null));
        assertNotNull(validateDetails("  "));
        assertNotNull(validateDetails(repeat(256)));
    }

    @Test
    public void wholeRequests() {
        assertNull(validate(new RegisterClientRequest("dana", "password", "Dana")));
        assertNotNull(validate(new RegisterClientRequest("dan", "password", "Dana")));
        assertNotNull(validate(new RegisterClientRequest("dana", "short", "Dana")));
        assertNotNull(validate(new RegisterClientRequest("dana", "password", null)));

        assertNull(validate(new RegisterSupplierRequest("dana", "password", "Dana", "DJ")));
        assertNotNull(validate(new RegisterSupplierRequest("dana", "password", "Dana", " ")));

        assertNull(validate(new UpdateProfileRequest("Dana", "DJ")));
        assertNotNull(validate(new UpdateProfileRequest("", "DJ")));
        assertNotNull(validate(new UpdateProfileRequest("Dana", null)));

        assertNotNull(validate((RegisterRequest) null));
        assertNotNull(validate((UpdateProfileRequest) null));
    }

    //helper funcs
    private static String repeat(int length) {
        return "a".repeat(length);
    }
}
