package com.acme.motus.inspectionmanagement.application.internal.queryservices;

import com.acme.motus.inspectionmanagement.application.queryservices.InspectionQueryService;
import com.acme.motus.inspectionmanagement.domain.model.aggregates.Inspection;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetAllInspectionsQuery;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetInspectionByIdQuery;
import com.acme.motus.inspectionmanagement.domain.model.queries.GetInspectionsByVehicleIdQuery;
import com.acme.motus.inspectionmanagement.domain.repositories.InspectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InspectionQueryServiceImpl implements InspectionQueryService {

    private final InspectionRepository inspectionRepository;

    @Override
    public Optional<Inspection> handle(GetInspectionByIdQuery query) {
        return inspectionRepository.findById(query.inspectionId());
    }

    @Override
    public List<Inspection> handle(GetAllInspectionsQuery query) {
        return inspectionRepository.findAll();
    }

    @Override
    public List<Inspection> handle(GetInspectionsByVehicleIdQuery query) {
        return inspectionRepository.findByVehicleId(query.vehicleId());
    }
}
