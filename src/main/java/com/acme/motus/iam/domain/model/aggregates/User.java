package com.acme.motus.iam.domain.model.aggregates;

import com.acme.motus.iam.domain.model.events.UserCreatedEvent;
import com.acme.motus.iam.domain.model.valueobjects.Email;
import com.acme.motus.iam.domain.model.valueobjects.PasswordHash;
import com.acme.motus.iam.domain.model.valueobjects.Role;
import com.acme.motus.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.Objects;

/**
 * User aggregate root. A DRIVER carries a license number; a FLEET_MANAGER carries an employee code.
 */
@NullMarked
@Getter
public class User extends AbstractDomainAggregateRoot {

    private @Nullable Long id;
    private Email email;
    private PasswordHash passwordHash;
    private String name;
    private Role role;
    private @Nullable String licenseNumber;
    private @Nullable String employeeCode;

    private User(@Nullable Long id,
                 Email email,
                 PasswordHash passwordHash,
                 String name,
                 Role role,
                 @Nullable String licenseNumber,
                 @Nullable String employeeCode) {
        this.id = id;
        this.email = Objects.requireNonNull(email, "email is required");
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash is required");
        this.name = requireName(name);
        this.role = Objects.requireNonNull(role, "role is required");

        String license = blankToNull(licenseNumber);
        String code = blankToNull(employeeCode);
        switch (role) {
            case DRIVER -> {
                if (license == null) {
                    throw new IllegalArgumentException("A driver requires a license number");
                }
                this.licenseNumber = license;
                this.employeeCode = null;
            }
            case FLEET_MANAGER -> {
                if (code == null) {
                    throw new IllegalArgumentException("A fleet manager requires an employee code");
                }
                this.licenseNumber = null;
                this.employeeCode = code;
            }
        }
    }

    /**
     * Creates a brand-new user (no identity yet).
     */
    public static User create(Email email,
                              PasswordHash passwordHash,
                              String name,
                              Role role,
                              @Nullable String licenseNumber,
                              @Nullable String employeeCode) {
        return new User(null, email, passwordHash, name, role, licenseNumber, employeeCode);
    }

    /**
     * Rebuilds a user from persisted state. Registers no events.
     */
    public static User reconstitute(Long id,
                                    Email email,
                                    PasswordHash passwordHash,
                                    String name,
                                    Role role,
                                    @Nullable String licenseNumber,
                                    @Nullable String employeeCode) {
        Objects.requireNonNull(id, "id is required to reconstitute a User");
        return new User(id, email, passwordHash, name, role, licenseNumber, employeeCode);
    }

    /**
     * Called by the repository adapter once the identity has been assigned, to register the creation event.
     */
    public void onCreated() {
        Objects.requireNonNull(id, "id must be assigned before onCreated()");
        registerDomainEvent(new UserCreatedEvent(id, email.address(), role, Instant.now()));
    }

    public void rename(String newName) {
        this.name = requireName(newName);
    }

    public void changePasswordHash(PasswordHash newHash) {
        this.passwordHash = Objects.requireNonNull(newHash, "passwordHash is required");
    }

    private static String requireName(@Nullable String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        String trimmed = name.trim();
        if (trimmed.length() > 120) {
            throw new IllegalArgumentException("Name must not exceed 120 characters");
        }
        return trimmed;
    }

    private static @Nullable String blankToNull(@Nullable String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
