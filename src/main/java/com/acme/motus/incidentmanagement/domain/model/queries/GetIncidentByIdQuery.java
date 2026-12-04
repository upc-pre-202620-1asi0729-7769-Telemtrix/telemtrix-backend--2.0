package com.acme.motus.incidentmanagement.domain.model.queries;

public record GetIncidentByIdQuery(Long incidentId) {

    public GetIncidentByIdQuery {
        if (incidentId == null || incidentId <= 0) {
            throw new IllegalArgumentException("Incident id must be a positive number");
        }
    }
}
