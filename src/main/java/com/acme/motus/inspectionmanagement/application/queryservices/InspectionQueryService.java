package com.acme.motus.inspectionmanagement.application.queryservices;

import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetAllInspectionsQuery;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetInspectionByIdQuery;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetInspectionsByVehicleIdQuery;

import java.util.List;
import java.util.Optional;

/**
 * Read-side use cases for inspections.
 */
public interface InspectionQueryService {

    Optional<Inspection> handle(GetInspectionByIdQuery query);

    List<Inspection> handle(GetAllInspectionsQuery query);

    List<Inspection> handle(GetInspectionsByVehicleIdQuery query);
}
