package com.acme.motus.incidentmanagement.application.internal.queryservices;

import com.acme.motus.incidentmanagement.application.queryservices.IncidentQueryService;
import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.domain.model.queries.GetAllIncidentsQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentByIdQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentsBySeverityQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentsByVehicleIdQuery;
import com.acme.motus.incidentmanagement.domain.repositories.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IncidentQueryServiceImpl implements IncidentQueryService {

    private final IncidentRepository incidentRepository;

    @Override
    public Optional<Incident> handle(GetIncidentByIdQuery query) {
        return incidentRepository.findById(query.incidentId());
    }

    @Override
    public List<Incident> handle(GetAllIncidentsQuery query) {
        return incidentRepository.findAll();
    }

    @Override
    public List<Incident> handle(GetIncidentsByVehicleIdQuery query) {
        return incidentRepository.findByVehicleId(query.vehicleId());
    }

    @Override
    public List<Incident> handle(GetIncidentsBySeverityQuery query) {
        return incidentRepository.findBySeverity(query.severity());
    }
}
