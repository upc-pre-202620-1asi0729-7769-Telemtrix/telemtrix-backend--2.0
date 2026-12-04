package com.acme.motus.iam.application.commandservices;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.commands.SignUpCommand;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;

/**
 * Write-side use cases for users.
 */
public interface UserCommandService {

    /**
     * Registers a new user. Fails with a conflict when the email is already registered.
     */
    Result<User, ApplicationError> handle(SignUpCommand command);
}
