package com.acme.motus.iam.application.internal.commandservices;

import com.acme.motus.iam.application.commandservices.UserCommandService;
import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.commands.SignUpCommand;
import com.acme.motus.iam.domain.model.valueobjects.Email;
import com.acme.motus.iam.domain.model.valueobjects.PasswordHash;
import com.acme.motus.iam.domain.repositories.UserRepository;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserCommandServiceImpl implements UserCommandService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public Result<User, ApplicationError> handle(SignUpCommand command) {
        try {
            Email email = new Email(command.email());
            if (userRepository.existsByEmail(email)) {
                return Result.failure(ApplicationError.conflict(
                        "error.user.email_taken",
                        "The email " + email.address() + " is already registered"));
            }
            PasswordHash passwordHash = new PasswordHash(passwordEncoder.encode(command.password()));
            User user = User.create(
                    email,
                    passwordHash,
                    command.name(),
                    command.role(),
                    command.licenseNumber(),
                    command.employeeCode());
            return Result.success(userRepository.save(user));
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("error.validation.invalid_argument", ex.getMessage()));
        }
    }
}
