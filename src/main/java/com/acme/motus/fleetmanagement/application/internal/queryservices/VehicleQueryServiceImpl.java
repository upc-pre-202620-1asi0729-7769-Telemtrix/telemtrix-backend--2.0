package com.acme.motus.fleetmanagement.application.internal.queryservices;

import com.acme.motus.fleetmanagement.application.queryservices.VehicleQueryService;
import com.acme.motus.fleetmanagement.domain.model.aggregates.Vehicle;
import com.acme.motus.fleetmanagement.domain.model.queries.GetAllVehiclesQuery;
import com.acme.motus.fleetmanagement.domain.model.queries.GetVehicleByIdQuery;
import com.acme.motus.fleetmanagement.domain.model.queries.GetVehiclesByStatusQuery;
import com.acme.motus.fleetmanagement.domain.repositories.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehicleQueryServiceImpl implements VehicleQueryService {

    private final VehicleRepository vehicleRepository;

    @Override
    public Optional<Vehicle> handle(GetVehicleByIdQuery query) {
        return vehicleRepository.findById(query.vehicleId());
    }

    @Override
    public List<Vehicle> handle(GetAllVehiclesQuery query) {
        return vehicleRepository.findAll();
    }

    @Override
    public List<Vehicle> handle(GetVehiclesByStatusQuery query) {
        return vehicleRepository.findByStatus(query.status());
    }
}
