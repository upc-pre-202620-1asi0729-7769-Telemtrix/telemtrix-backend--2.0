package com.acme.motus.maintenancemanagement.application.internal.queryservices;

import com.acme.motus.maintenancemanagement.application.queryservices.MaintenanceOrderQueryService;
import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetAllMaintenanceOrdersQuery;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetMaintenanceOrderByIdQuery;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetMaintenanceOrdersByStatusQuery;
import com.acme.motus.maintenancemanagement.domain.repositories.MaintenanceOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaintenanceOrderQueryServiceImpl implements MaintenanceOrderQueryService {

    private final MaintenanceOrderRepository maintenanceOrderRepository;

    @Override
    public Optional<MaintenanceOrder> handle(GetMaintenanceOrderByIdQuery query) {
        return maintenanceOrderRepository.findById(query.orderId());
    }

    @Override
    public List<MaintenanceOrder> handle(GetAllMaintenanceOrdersQuery query) {
        return maintenanceOrderRepository.findAll();
    }

    @Override
    public List<MaintenanceOrder> handle(GetMaintenanceOrdersByStatusQuery query) {
        return maintenanceOrderRepository.findByStatus(query.status());
    }
}
