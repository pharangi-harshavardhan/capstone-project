package com.epam.ecommerce.model;

import jakarta.persistence.*;
import java.util.Locale;

@Entity
@Table(name = "users")
public class UserAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    private String phone;

    @Version
    private Long version;

    protected UserAccount() {}

    public UserAccount(Long id, String name, String email, String passwordHash, String phone) {
        this.id = id;
        this.name = requireText(name, "Name");
        this.email = requireText(email, "Email").toLowerCase(Locale.ROOT);
        this.passwordHash = requireText(passwordHash, "Password hash");
        this.phone = (phone == null || phone.isBlank()) ? null : phone.trim();
    }

    public static Builder builder() { return new Builder(); }

    public Long id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public String passwordHash() { return passwordHash; }
    public String phone() { return phone; }

    public void updateProfile(String newName, String newPhone) {
        this.name = requireText(newName, "Name");
        this.phone = (newPhone == null || newPhone.isBlank()) ? null : newPhone.trim();
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        return value.trim();
    }

    public static class Builder {
        private Long id;
        private String name, email, passwordHash, phone;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder passwordHash(String passwordHash) { this.passwordHash = passwordHash; return this; }
        public Builder phone(String phone) { this.phone = phone; return this; }
        public UserAccount build() { return new UserAccount(id, name, email, passwordHash, phone); }
    }
}
