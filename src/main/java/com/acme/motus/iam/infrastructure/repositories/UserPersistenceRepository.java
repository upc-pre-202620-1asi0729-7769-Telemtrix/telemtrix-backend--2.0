package com.acme.motus.iam.infrastructure.repositories;

import com.acme.motus.iam.infrastructure.entities.UserPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserPersistenceRepository extends JpaRepository<UserPersistenceEntity, Long> {

    Optional<UserPersistenceEntity> findByEmail(String email);

    boolean existsByEmail(String email);
}
