package com.acme.motus.inspectionmanagement.infrastructure.entities;

import com.acme.motus.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "inspections",
        indexes = @Index(name = "idx_inspections_vehicle_id", columnList = "vehicle_id"))
@Getter
@Setter
@NoArgsConstructor
public class InspectionPersistenceEntity extends AuditableAbstractPersistenceEntity {

    @Column(name = "vehicle_id", nullable = false)
    private Long vehicleId;

    @Column(name = "inspector_id", nullable = false)
    private Long inspectorId;

    @Column(name = "inspection_date", nullable = false)
    private Instant date;

    @Column(length = 1000)
    private String observations;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "inspection_items", joinColumns = @JoinColumn(name = "inspection_id"))
    @OrderColumn(name = "item_order")
    private List<InspectionItemEmbeddable> items = new ArrayList<>();
}
