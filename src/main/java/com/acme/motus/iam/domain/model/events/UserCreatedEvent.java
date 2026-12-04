package com.acme.motus.iam.domain.model.events;

import com.acme.motus.iam.domain.model.valueobjects.Role;

import java.time.Instant;

/**
 * Raised once a user has been persisted.
 */
public record UserCreatedEvent(Long userId, String email, Role role, Instant occurredOn) {
}
