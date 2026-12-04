package com.acme.motus.incidentmanagement.application.queryservices;

import com.acme.motus.incidentmanagement.domain.model.aggregates.Incident;
import com.acme.motus.incidentmanagement.domain.model.queries.GetAllIncidentsQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentByIdQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentsBySeverityQuery;
import com.acme.motus.incidentmanagement.domain.model.queries.GetIncidentsByVehicleIdQuery;

import java.util.List;
import java.util.Optional;

/**
 * Read-side use cases for incidents.
 */
public interface IncidentQueryService {

    Optional<Incident> handle(GetIncidentByIdQuery query);

    List<Incident> handle(GetAllIncidentsQuery query);

    List<Incident> handle(GetIncidentsByVehicleIdQuery query);

    List<Incident> handle(GetIncidentsBySeverityQuery query);
}
