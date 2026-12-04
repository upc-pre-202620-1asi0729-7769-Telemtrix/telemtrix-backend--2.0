package com.acme.motus.iam.infrastructure.assemblers;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.valueobjects.Email;
import com.acme.motus.iam.domain.model.valueobjects.PasswordHash;
import com.acme.motus.iam.infrastructure.entities.UserPersistenceEntity;

/**
 * Maps between the User aggregate and its JPA entity.
 */
public final class UserPersistenceAssembler {

    private UserPersistenceAssembler() {
    }

    public static User toDomainFromPersistence(UserPersistenceEntity entity) {
        return User.reconstitute(
                entity.getId(),
                new Email(entity.getEmail()),
                new PasswordHash(entity.getPasswordHash()),
                entity.getName(),
                entity.getRole(),
                entity.getLicenseNumber(),
                entity.getEmployeeCode());
    }

    public static UserPersistenceEntity toPersistenceFromDomain(User user) {
        UserPersistenceEntity entity = new UserPersistenceEntity();
        copyToPersistence(user, entity);
        return entity;
    }

    /**
     * Copies the aggregate state into an existing (managed) entity, keeping its identity and audit fields.
     */
    public static void copyToPersistence(User user, UserPersistenceEntity entity) {
        entity.setEmail(user.getEmail().address());
        entity.setPasswordHash(user.getPasswordHash().value());
        entity.setName(user.getName());
        entity.setRole(user.getRole());
        entity.setLicenseNumber(user.getLicenseNumber());
        entity.setEmployeeCode(user.getEmployeeCode());
    }
}
