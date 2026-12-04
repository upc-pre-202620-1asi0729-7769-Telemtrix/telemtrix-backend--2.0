package com.acme.motus.incidentmanagement.domain.model.commands;

public record DeleteIncidentCommand(Long incidentId) {

    public DeleteIncidentCommand {
        if (incidentId == null || incidentId <= 0) {
            throw new IllegalArgumentException("Incident id must be a positive number");
        }
    }
}
