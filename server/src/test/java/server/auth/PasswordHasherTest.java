package server.auth;

import org.junit.Test;

import static org.junit.Assert.*;

public class PasswordHasherTest {
    private static final String PASSWORD = "Secret-סיסמה-1";

    @Test
    public void verifiesOnlyTheCorrectPassword() {
        String stored = PasswordHasher.hash(PASSWORD);
        assertTrue(PasswordHasher.verify(PASSWORD, stored));
        assertFalse(PasswordHasher.verify("secret-סיסמה-1", stored));
        assertFalse(PasswordHasher.verify(PASSWORD + " ", stored));
        assertFalse(PasswordHasher.verify("", stored));
        assertFalse(PasswordHasher.verify(null, stored));
    }

    @Test
    public void hashHidesPasswordAndFitsTheColumn() {
        String stored = PasswordHasher.hash(PASSWORD);
        assertFalse(stored.contains(PASSWORD));
        assertTrue(stored.length() <= 255);
    }

    @Test
    public void samePasswordGetsDifferentHashes() {
        assertNotEquals(PasswordHasher.hash(PASSWORD), PasswordHasher.hash(PASSWORD));
    }

    @Test
    public void malformedStoredValuesAreRejected() {
        String[] parts = PasswordHasher.hash(PASSWORD).split("\\$");
        String[] malformed = {
                null, "", PASSWORD, "$$$",
                "other$" + parts[1] + "$" + parts[2] + "$" + parts[3],
                parts[0] + "$abc$" + parts[2] + "$" + parts[3],
                parts[0] + "$0$" + parts[2] + "$" + parts[3],
                parts[0] + "$" + parts[1] + "$$" + parts[3],
                parts[0] + "$" + parts[1] + "$" + parts[2] + "$",
                parts[0] + "$" + parts[1] + "$" + parts[2] + "$***"
        };
        for (String stored : malformed) {
            assertFalse("accepted: " + stored, PasswordHasher.verify(PASSWORD, stored));
        }
    }

    @Test
    public void emptyPasswordCannotBeHashed() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(""));
    }
}
