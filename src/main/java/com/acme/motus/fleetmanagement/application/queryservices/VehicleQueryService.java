package com.acme.motus.fleetmanagement.application.queryservices;

import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.queries.GetAllVehiclesQuery;
import com.acme.motus.fleetmanagement.domain.model.queries.GetVehicleByIdQuery;
import com.acme.motus.fleetmanagement.domain.model.queries.GetVehiclesByStatusQuery;

import java.util.List;
import java.util.Optional;

/**
 * Read-side use cases for vehicles.
 */
public interface VehicleQueryService {

    Optional<Vehicle> handle(GetVehicleByIdQuery query);

    List<Vehicle> handle(GetAllVehiclesQuery query);

    List<Vehicle> handle(GetVehiclesByStatusQuery query);
}
