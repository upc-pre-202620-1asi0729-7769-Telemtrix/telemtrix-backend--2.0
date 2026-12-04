package com.acme.motus.iam.infrastructure.security;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.valueobjects.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security view of a Motus user. The authority is {@code ROLE_<role>}.
 */
public class MotusUserDetails implements UserDetails {

    private static final long serialVersionUID = 1L;

    @Getter
    private final Long userId;
    @Getter
    private final String name;
    @Getter
    private final Role role;
    private final String email;
    private final String passwordHash;

    public MotusUserDetails(Long userId, String email, String passwordHash, String name, Role role) {
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.role = role;
    }

    public static MotusUserDetails from(User user) {
        return new MotusUserDetails(
                user.getId(),
                user.getEmail().address(),
                user.getPasswordHash().value(),
                user.getName(),
                user.getRole());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }
}
