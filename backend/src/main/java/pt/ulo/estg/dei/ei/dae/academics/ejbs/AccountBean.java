package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.*;
import jakarta.inject.Inject;
import jakarta.persistence.*;
import jakarta.ws.rs.*;
import java.util.List;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.security.TokenIssuer;
import static pt.ulo.estg.dei.ei.dae.academics.ejbs.HistoryBean.now;

@Stateless
public class AccountBean {
    @PersistenceContext private EntityManager em;
    @EJB private UserBean users;
    @EJB private HistoryBean history;
    @Inject private TokenIssuer tokens;

    private User account(long id) {
        var user = em.find(User.class, id, LockModeType.PESSIMISTIC_WRITE);
        if (user == null) throw new NotFoundException("User not found");
        return user;
    }
    private static UserRole role(String value) {
        UserRole role = UserRole.valueOf(value);
        if (role == UserRole.SENSOR || role == UserRole.LOGISTICS)
            throw new BadRequestException("Service identities cannot log in");
        return role;
    }
    private AccountViews.Profile profile(User u) {
        return new AccountViews.Profile(u.getId(), u.getUsername(), u.getName(), u.getEmail(), u.getRole().name(), u.isActive());
    }
    private void log(User u, String action, String details) {
        history.record("USER", u.getId(), action, now(), details);
    }
    public AccountViews.Login login(Requests.Login credentials) {
        var user = users.authenticate(credentials.username, credentials.password);
        if (user == null) throw new NotAuthorizedException("Bearer");
        log(user, "LOGIN", "Login completed");
        return new AccountViews.Login(tokens.issue(user), user.getUsername(), user.getName(), user.getEmail(), user.getRole().name());
    }
    public AccountViews.Profile me(String name) { return profile(users.find(name)); }
    public void password(String name, Requests.Password input) {
        var u = users.find(name);
        em.refresh(u, LockModeType.PESSIMISTIC_WRITE);
        if (!UserBean.verifyPassword(input.currentPassword, u.getPasswordHash()))
            throw new BadRequestException("Incorrect current password");
        u.setPasswordHash(UserBean.hashPassword(input.newPassword));
        u.revokeTokens();
        log(u, "PASSWORD_CHANGED", "Password changed");
    }
    public void logout(String name) {
        var u = users.find(name);
        em.refresh(u, LockModeType.PESSIMISTIC_WRITE);
        u.revokeTokens();
        log(u, "LOGOUT", "Logout completed");
    }
    public List<AccountViews.Profile> list() {
        return em.createQuery("select u from User u order by u.id", User.class).getResultList()
                .stream().map(this::profile).toList();
    }
    public AccountViews.Profile create(Requests.User input) {
        if (users.find(input.username) != null) throw new WebApplicationException("Username already exists", 409);
        var u = new User(input.username, UserBean.hashPassword(input.password), input.name, role(input.role), null);
        u.setEmail(input.email);
        em.persist(u);
        em.flush();
        u.setCustomerId(u.getId());
        log(u, "CREATED", "User account created");
        return profile(u);
    }
    public AccountViews.Role role(long id, Requests.Role input) {
        var u = account(id);
        u.setRole(role(input.role));
        u.revokeTokens();
        log(u, "ROLE_CHANGED", "Role set to " + u.getRole());
        return new AccountViews.Role(id, u.getUsername(), u.getRole().name());
    }
    public AccountViews.Status status(long id, Requests.Active input) {
        var u = account(id);
        u.setActive(input.active);
        u.revokeTokens();
        log(u, "STATUS_CHANGED", input.active ? "Account activated" : "Account deactivated");
        return new AccountViews.Status(id, u.getUsername(), u.isActive());
    }
    public AccountViews.Edited edit(long id, Requests.Edit input) {
        var u = account(id);
        u.setName(input.name);
        u.setEmail(input.email);
        var customer = em.find(Customer.class, u.getCustomerId());
        if (customer != null) customer.setName(input.name);
        log(u, "EDITED", "Profile edited");
        return new AccountViews.Edited(id, u.getUsername(), u.getName(), u.getEmail(), u.getRole().name());
    }
    public List<OrderViews.History> history(long id) {
        account(id);
        return history.list("USER", id);
    }
}
