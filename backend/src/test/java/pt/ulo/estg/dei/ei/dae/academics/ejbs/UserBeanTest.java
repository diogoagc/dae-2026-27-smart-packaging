package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserBeanTest {
    @Test
    void passwordsAreSaltedAndVerifiedWithoutStoringPlaintext() {
        String first = UserBean.hashPassword("demo123");
        String second = UserBean.hashPassword("demo123");
        assertNotEquals(first, second); assertFalse(first.contains("demo123"));
        assertTrue(UserBean.verifyPassword("demo123", first));
        assertFalse(UserBean.verifyPassword("wrong", first));
    }

    @Test
    void invalidStoredHashesAndNullInputsDoNotAuthenticate() {
        assertFalse(UserBean.verifyPassword("demo123", "not-a-hash"));
        assertFalse(UserBean.verifyPassword("demo123", "1:bad:hash"));
        assertFalse(UserBean.verifyPassword(null, null));
    }
}
