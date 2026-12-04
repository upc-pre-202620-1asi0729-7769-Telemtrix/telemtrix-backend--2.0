package com.acme.motus.fleetmanagement.domain.model.events;

import com.acme.motus.fleetmanagement.domain.model.valueobjects.VehicleStatus;

import java.time.Instant;

/**
 * Raised once a vehicle has been persisted.
 */
public record VehicleCreatedEvent(Long vehicleId, String plate, VehicleStatus status, Instant occurredOn) {
}
