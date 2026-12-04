package com.acme.motus.shared.infrastructure.persistence.jpa.configuration.strategy;

import io.github.encryptorcode.pluralize.Pluralize;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

/**
 * Physical naming strategy: snake_case columns and snake_case pluralized table names.
 * Example: {@code MaintenanceOrder} becomes {@code maintenance_orders}.
 */
public class SnakeCaseWithPluralizedTablePhysicalNamingStrategy extends CamelCaseToUnderscoresNamingStrategy {

    @Override
    public Identifier toPhysicalTableName(Identifier logicalName, JdbcEnvironment jdbcEnvironment) {
        Identifier snakeCase = super.toPhysicalTableName(logicalName, jdbcEnvironment);
        if (snakeCase == null) {
            return null;
        }
        String pluralized = Pluralize.pluralize(snakeCase.getText());
        return Identifier.toIdentifier(pluralized, snakeCase.isQuoted());
    }
}
