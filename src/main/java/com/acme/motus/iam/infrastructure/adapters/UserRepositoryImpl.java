package com.acme.motus.iam.infrastructure.adapters;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.valueobjects.Email;
import com.acme.motus.iam.domain.repositories.UserRepository;
import com.acme.motus.iam.infrastructure.assemblers.UserPersistenceAssembler;
import com.acme.motus.iam.infrastructure.entities.UserPersistenceEntity;
import com.acme.motus.iam.infrastructure.repositories.UserPersistenceRepository;
import com.acme.motus.shared.infrastructure.events.DomainEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * JPA adapter for the domain {@link UserRepository} port.
 * After save() it assigns identity, registers the creation event and publishes all pending events.
 */
@Component
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    @Override
    public User save(User user) {
        boolean isNew = user.getId() == null;
        UserPersistenceEntity entity;
        if (isNew) {
            entity = UserPersistenceAssembler.toPersistenceFromDomain(user);
        } else {
            entity = persistenceRepository.findById(user.getId())
                    .orElseThrow(() -> new NoSuchElementException("User not found: " + user.getId()));
            UserPersistenceAssembler.copyToPersistence(user, entity);
        }
        UserPersistenceEntity saved = persistenceRepository.save(entity);
        User savedUser = UserPersistenceAssembler.toDomainFromPersistence(saved);
        if (isNew) {
            savedUser.onCreated();
        }
        domainEventPublisher.publishAll(user);
        domainEventPublisher.publishAll(savedUser);
        return savedUser;
    }

    @Override
    public Optional<User> findById(Long id) {
        return persistenceRepository.findById(id).map(UserPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return persistenceRepository.findByEmail(email.address()).map(UserPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<User> findAll() {
        return persistenceRepository.findAll().stream()
                .map(UserPersistenceAssembler::toDomainFromPersistence)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return persistenceRepository.existsById(id);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return persistenceRepository.existsByEmail(email.address());
    }
}
