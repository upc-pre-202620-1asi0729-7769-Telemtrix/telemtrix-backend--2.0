package com.acme.motus.incidentmanagement.domain.model.valueobjects;

/**
 * Lifecycle of an incident. It only changes when a fleet manager acts on it.
 */
public enum IncidentStatus {
    /** Reported by a driver, nobody has taken care of it yet. */
    OPEN,
    /** The fleet manager linked a maintenance order to it. */
    IN_MAINTENANCE,
    /** The fleet manager marked it as solved. */
    RESOLVED
}
