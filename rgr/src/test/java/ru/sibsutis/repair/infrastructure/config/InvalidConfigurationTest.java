package ru.sibsutis.repair.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import ru.sibsutis.repair.RepairApplication;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvalidConfigurationTest {
    @Test
    void refusesToStartWhenUrgentSlaIsNotShorter() {
        assertThatThrownBy(() -> {
            try (ConfigurableApplicationContext context = new SpringApplicationBuilder(RepairApplication.class)
                    .web(WebApplicationType.NONE)
                    .run("--repair.sla.urgent=48h", "--spring.main.banner-mode=off")) {
                throw new AssertionError("Application started with an invalid SLA");
            }
        }).hasRootCauseMessage("repair.sla.urgent must be shorter than repair.sla.normal");
    }
}
