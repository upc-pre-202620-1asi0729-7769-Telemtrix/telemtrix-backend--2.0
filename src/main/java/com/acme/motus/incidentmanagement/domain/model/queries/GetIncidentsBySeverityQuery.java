package com.acme.motus.incidentmanagement.domain.model.queries;

import com.acme.motus.incidentmanagement.domain.model.valueobjects.Severity;

public record GetIncidentsBySeverityQuery(Severity severity) {

    public GetIncidentsBySeverityQuery {
        if (severity == null) {
            throw new IllegalArgumentException("Severity is required");
        }
    }
}
