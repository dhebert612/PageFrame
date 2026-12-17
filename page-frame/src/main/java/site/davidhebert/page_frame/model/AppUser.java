package site.davidhebert.page_frame.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A person who can log in. "user" is a reserved word in PostgreSQL, hence app_user. */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 320)
    private String email;

    /** Never the password itself: a BCrypt hash, prefixed with {bcrypt} by the DelegatingPasswordEncoder. */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public AppUser(String email, String passwordHash, String displayName) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("email must not be blank");
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("password hash must not be blank");
        if (displayName == null || displayName.isBlank()) throw new IllegalArgumentException("display name must not be blank");
        this.email = email;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.createdAt = Instant.now();
    }

    protected AppUser() {}

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getDisplayName() { return displayName; }
    public Instant getCreatedAt() { return createdAt; }
}
