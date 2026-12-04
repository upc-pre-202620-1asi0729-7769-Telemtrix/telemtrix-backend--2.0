package com.acme.motus.iam.application.queryservices;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.queries.GetAllUsersQuery;
import com.acme.motus.iam.domain.model.queries.GetUserByEmailQuery;
import com.acme.motus.iam.domain.model.queries.GetUserByIdQuery;

import java.util.List;
import java.util.Optional;

/**
 * Read-side use cases for users.
 */
public interface UserQueryService {

    Optional<User> handle(GetUserByIdQuery query);

    Optional<User> handle(GetUserByEmailQuery query);

    List<User> handle(GetAllUsersQuery query);
}
