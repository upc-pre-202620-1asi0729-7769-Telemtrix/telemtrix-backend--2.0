package com.acme.motus.iam.domain.repositories;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.valueobjects.Email;

import java.util.List;
import java.util.Optional;

/**
 * Domain port for user persistence. Implemented by a JPA adapter in the infrastructure layer.
 */
public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByEmail(Email email);

    List<User> findAll();

    boolean existsById(Long id);

    boolean existsByEmail(Email email);
}
