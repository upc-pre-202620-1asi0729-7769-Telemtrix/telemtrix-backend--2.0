package com.acme.motus.iam.interfaces.rest.transform;

import com.acme.motus.iam.domain.model.commands.SignInCommand;
import com.acme.motus.iam.interfaces.rest.resources.SignInResource;

public final class SignInCommandFromResourceAssembler {

    private SignInCommandFromResourceAssembler() {
    }

    public static SignInCommand toCommandFromResource(SignInResource resource) {
        return new SignInCommand(resource.email(), resource.password());
    }
}
