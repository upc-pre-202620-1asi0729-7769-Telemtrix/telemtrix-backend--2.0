package com.acme.motus.iam.application.internal.queryservices;

import com.acme.motus.iam.application.queryservices.UserQueryService;
import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.queries.GetAllUsersQuery;
import com.acme.motus.iam.domain.model.queries.GetUserByEmailQuery;
import com.acme.motus.iam.domain.model.queries.GetUserByIdQuery;
import com.acme.motus.iam.domain.model.valueobjects.Email;
import com.acme.motus.iam.domain.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserQueryServiceImpl implements UserQueryService {

    private final UserRepository userRepository;

    @Override
    public Optional<User> handle(GetUserByIdQuery query) {
        return userRepository.findById(query.userId());
    }

    @Override
    public Optional<User> handle(GetUserByEmailQuery query) {
        try {
            return userRepository.findByEmail(new Email(query.email()));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    @Override
    public List<User> handle(GetAllUsersQuery query) {
        return userRepository.findAll();
    }
}
