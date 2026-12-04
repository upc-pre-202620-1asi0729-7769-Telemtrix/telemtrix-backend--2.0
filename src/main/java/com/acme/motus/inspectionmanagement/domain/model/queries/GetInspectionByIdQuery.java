package com.acme.motus.inspectionmanagement.domain.model.queries;

public record GetInspectionByIdQuery(Long inspectionId) {

    public GetInspectionByIdQuery {
        if (inspectionId == null || inspectionId <= 0) {
            throw new IllegalArgumentException("Inspection id must be a positive number");
        }
    }
}
