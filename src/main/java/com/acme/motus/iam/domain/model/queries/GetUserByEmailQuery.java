package com.acme.motus.iam.domain.model.queries;

public record GetUserByEmailQuery(String email) {

    public GetUserByEmailQuery {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
    }
}
