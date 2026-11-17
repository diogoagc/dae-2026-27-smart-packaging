package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import pt.ulo.estg.dei.ei.dae.academics.entities.User;
import pt.ulo.estg.dei.ei.dae.academics.entities.UserRole;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@Stateless
public class UserBean {
    private static final int ITERATIONS = 120000;
    @PersistenceContext
    private EntityManager entityManager;

    public User find(String username) {
        return entityManager.createQuery("select u from User u where u.username=:name", User.class)
                .setParameter("name", username).getResultStream().findFirst().orElse(null);
    }

    public void create(String username, String password, String name, UserRole role, Long customerId) {
        if (find(username) == null) {
            entityManager.persist(new User(username, hashPassword(password), name, role, customerId));
        }
    }

    public User authenticate(String username, String password) {
        var user = find(username);
        return user != null && user.isActive() && verifyPassword(password, user.getPasswordHash()) ? user : null;
    }

    public static String hashPassword(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        var encoder = Base64.getEncoder();
        return ITERATIONS + ":" + encoder.encodeToString(salt) + ":"
                + encoder.encodeToString(derive(password, salt, ITERATIONS));
    }

    public static boolean verifyPassword(String password, String stored) {
        if (password == null || stored == null) {
            return false;
        }
        try {
            String[] parts = stored.split(":");
            if (parts.length != 3) {
                return false;
            }
            int iterations = Integer.parseInt(parts[0]);
            if (iterations < 10000 || iterations > 1000000) {
                return false;
            }
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            return MessageDigest.isEqual(expected, derive(password, salt, iterations));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derive(String password, byte[] salt, int iterations) {
        var spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing is unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }
}
