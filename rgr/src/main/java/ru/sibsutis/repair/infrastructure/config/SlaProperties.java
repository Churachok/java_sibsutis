package ru.sibsutis.repair.infrastructure.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("repair.sla")
public record SlaProperties(Duration normal, Duration urgent) {
    public SlaProperties {
        if (normal == null || urgent == null || normal.isNegative() || normal.isZero()
                || urgent.isNegative() || urgent.isZero()) {
            throw new IllegalArgumentException("repair.sla.normal and repair.sla.urgent must be positive");
        }
        if (urgent.compareTo(normal) >= 0) {
            throw new IllegalArgumentException("repair.sla.urgent must be shorter than repair.sla.normal");
        }
    }
}
