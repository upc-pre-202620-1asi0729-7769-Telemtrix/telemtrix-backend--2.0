package com.acme.motus.iam.application.internal.commandservices;

import com.acme.motus.iam.application.commandservices.AuthenticationCommandService;
import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.commands.SignInCommand;
import com.acme.motus.iam.domain.model.valueobjects.Email;
import com.acme.motus.iam.domain.repositories.UserRepository;
import com.acme.motus.iam.infrastructure.security.JwtService;
import com.acme.motus.shared.application.result.ApplicationError;
import com.acme.motus.shared.application.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthenticationCommandServiceImpl implements AuthenticationCommandService {

    private static final String INVALID_CREDENTIALS_CODE = "error.auth.invalid_credentials";
    private static final String INVALID_CREDENTIALS_MESSAGE = "Invalid email or password";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public Result<AuthenticatedUser, ApplicationError> handle(SignInCommand command) {
        Optional<User> found = findUser(command.email());
        // Same error for unknown email and wrong password: never reveal which one failed.
        if (found.isEmpty() || !passwordEncoder.matches(command.password(), found.get().getPasswordHash().value())) {
            return Result.failure(ApplicationError.unauthorized(INVALID_CREDENTIALS_CODE, INVALID_CREDENTIALS_MESSAGE));
        }
        User user = found.get();
        String token = jwtService.generateToken(user);
        return Result.success(new AuthenticatedUser(user, token));
    }

    private Optional<User> findUser(String rawEmail) {
        try {
            return userRepository.findByEmail(new Email(rawEmail));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }
}
