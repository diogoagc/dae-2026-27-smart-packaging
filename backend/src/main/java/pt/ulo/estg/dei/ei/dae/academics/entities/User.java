package pt.ulo.estg.dei.ei.dae.academics.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version private long version;
    private long tokenVersion;
    private boolean active = true;
    private String email;
    @NotBlank
    @Column(length = 64, unique = true)
    private String username;
    @NotBlank
    private String passwordHash;
    @NotBlank
    private String name;
    @NotNull
    @Enumerated(EnumType.STRING)
    private UserRole role;
    private Long customerId;

    public User() {
    }

    public User(String username, String passwordHash, String name, UserRole role, Long customerId) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.name = name;
        this.role = role;
        this.customerId = customerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getId() { return id; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public long getTokenVersion() { return tokenVersion; }
    public void revokeTokens() { tokenVersion++; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
