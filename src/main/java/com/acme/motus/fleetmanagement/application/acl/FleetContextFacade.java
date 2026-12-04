package com.acme.motus.fleetmanagement.application.acl;

/**
 * Anti-corruption facade exposed to other bounded contexts (vehicle-operations,
 * incident-management, inspection-management, maintenance-management).
 * Only primitives and ids cross the boundary, never fleet domain objects.
 */
public interface FleetContextFacade {

    /**
     * @return true when a vehicle with the given id exists.
     */
    boolean existsVehicleById(Long vehicleId);

    /**
     * Sends the vehicle to maintenance. Idempotent: does nothing when it is already in maintenance.
     *
     * @throws IllegalArgumentException when the vehicle does not exist
     * @throws IllegalStateException    when the transition is rejected
     */
    void markVehicleInMaintenance(Long vehicleId);

    /**
     * Returns the vehicle to service. Idempotent: does nothing when it is already available.
     *
     * @throws IllegalArgumentException when the vehicle does not exist
     * @throws IllegalStateException    when the transition is rejected
     */
    void markVehicleAvailable(Long vehicleId);
}
