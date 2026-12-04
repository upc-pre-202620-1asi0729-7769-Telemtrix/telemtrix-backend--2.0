package com.acme.motus.iam.application.commandservices;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.commands.SignInCommand;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;

/**
 * Authentication use cases.
 */
public interface AuthenticationCommandService {

    /**
     * A successfully authenticated user together with the issued JWT.
     */
    record AuthenticatedUser(User user, String token) {
    }

    /**
     * Validates the credentials and issues a JWT. Fails with UNAUTHORIZED on bad credentials.
     */
    Result<AuthenticatedUser, ApplicationError> handle(SignInCommand command);
}
