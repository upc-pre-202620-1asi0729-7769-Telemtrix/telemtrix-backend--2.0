package com.acme.motus.iam.interfaces.rest.transform;

import com.acme.motus.iam.application.commandservices.AuthenticationCommandService.AuthenticatedUser;
import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.interfaces.rest.resources.AuthenticatedUserResource;

public final class AuthenticatedUserResourceFromEntityAssembler {

    private AuthenticatedUserResourceFromEntityAssembler() {
    }

    public static AuthenticatedUserResource toResourceFromEntity(AuthenticatedUser authenticatedUser) {
        User user = authenticatedUser.user();
        return new AuthenticatedUserResource(
                user.getId(),
                user.getEmail().address(),
                user.getName(),
                user.getRole().name(),
                user.getLicenseNumber(),
                user.getEmployeeCode(),
                authenticatedUser.token());
    }
}
