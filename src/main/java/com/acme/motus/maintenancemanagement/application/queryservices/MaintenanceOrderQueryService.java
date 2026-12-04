package com.acme.motus.maintenancemanagement.application.queryservices;

import com.acme.motus.maintenancemanagement.domain.model.aggregates.MaintenanceOrder;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetAllMaintenanceOrdersQuery;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetMaintenanceOrderByIdQuery;
import com.acme.motus.maintenancemanagement.domain.model.queries.GetMaintenanceOrdersByStatusQuery;

import java.util.List;
import java.util.Optional;

/**
 * Read-side use cases for maintenance orders.
 */
public interface MaintenanceOrderQueryService {

    Optional<MaintenanceOrder> handle(GetMaintenanceOrderByIdQuery query);

    List<MaintenanceOrder> handle(GetAllMaintenanceOrdersQuery query);

    List<MaintenanceOrder> handle(GetMaintenanceOrdersByStatusQuery query);
}
