package com.acme.motus.iam.interfaces.rest.transform;

import com.acme.motus.iam.domain.model.commands.SignUpCommand;
import com.acme.motus.iam.interfaces.rest.resources.SignUpResource;

public final class SignUpCommandFromResourceAssembler {

    private SignUpCommandFromResourceAssembler() {
    }

    public static SignUpCommand toCommandFromResource(SignUpResource resource) {
        return new SignUpCommand(
                resource.email(),
                resource.password(),
                resource.name(),
                resource.role(),
                resource.licenseNumber(),
                resource.employeeCode());
    }
}
