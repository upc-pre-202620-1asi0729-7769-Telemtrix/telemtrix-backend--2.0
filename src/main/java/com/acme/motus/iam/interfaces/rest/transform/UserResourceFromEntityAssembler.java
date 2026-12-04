package com.acme.motus.iam.interfaces.rest.transform;

import com.acme.motus.iam.domain.model.aggregates.User;
import com.acme.motus.iam.interfaces.rest.resources.UserResource;

public final class UserResourceFromEntityAssembler {

    private UserResourceFromEntityAssembler() {
    }

    public static UserResource toResourceFromEntity(User user) {
        return new UserResource(
                user.getId(),
                user.getEmail().address(),
                user.getName(),
                user.getRole().name(),
                user.getLicenseNumber(),
                user.getEmployeeCode());
    }
}
