package com.acme.motus.vehicleoperations.application.internal.queryservices;

import com.acme.motus.vehicleoperations.application.queryservices.TelemetryQueryService;
import com.acme.motus.vehicleoperations.domain.model.aggregates.Telemetry;
import com.acme.motus.vehicleoperations.domain.model.queries.GetLatestTelemetryQuery;
import com.acme.motus.vehicleoperations.domain.model.queries.GetTelemetryByVehicleIdQuery;
import com.acme.motus.vehicleoperations.domain.repositories.TelemetryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TelemetryQueryServiceImpl implements TelemetryQueryService {

    private final TelemetryRepository telemetryRepository;

    @Override
    public List<Telemetry> handle(GetTelemetryByVehicleIdQuery query) {
        return telemetryRepository.findByVehicleId(query.vehicleId(), query.page(), query.size());
    }

    @Override
    public Optional<Telemetry> handle(GetLatestTelemetryQuery query) {
        return telemetryRepository.findLatestByVehicleId(query.vehicleId());
    }

    @Override
    public long countByVehicleId(Long vehicleId) {
        return telemetryRepository.countByVehicleId(vehicleId);
    }
}
