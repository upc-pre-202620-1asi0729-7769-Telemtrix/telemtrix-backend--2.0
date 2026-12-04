package com.acme.motus.iam.application.acl;

/**
 * Anti-corruption facade exposed to other bounded contexts.
 * Only primitives and ids cross the boundary, never IAM domain objects.
 */
public interface IamContextFacade {

    /**
     * @return the id of the user with the given email, or {@code 0L} when no such user exists.
     */
    Long fetchUserIdByEmail(String email);

    /**
     * @return true when a user with the given id exists.
     */
    boolean existsById(Long userId);
}
