package com.acme.motus.iam.application.acl;

import com.acme.motus.iam.application.queryservices.UserQueryService;
import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.domain.model.queries.GetUserByEmailQuery;
import com.acme.motus.iam.domain.model.queries.GetUserByIdQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IamContextFacadeImpl implements IamContextFacade {

    private final UserQueryService userQueryService;

    @Override
    public Long fetchUserIdByEmail(String email) {
        if (email == null || email.isBlank()) {
            return 0L;
        }
        return userQueryService.handle(new GetUserByEmailQuery(email))
                .map(User::getId)
                .orElse(0L);
    }

    @Override
    public boolean existsById(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }
        return userQueryService.handle(new GetUserByIdQuery(userId)).isPresent();
    }
}
