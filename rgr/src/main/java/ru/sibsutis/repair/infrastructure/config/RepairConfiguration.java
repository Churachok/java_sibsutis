package ru.sibsutis.repair.infrastructure.config;

import java.nio.file.Path;
import java.time.Clock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.sibsutis.repair.application.TechnicianRepository;
import ru.sibsutis.repair.application.TicketRepository;
import ru.sibsutis.repair.application.TicketService;
import ru.sibsutis.repair.application.WorkloadService;
import ru.sibsutis.repair.infrastructure.files.CsvReportWriter;

@Configuration
@EnableConfigurationProperties(SlaProperties.class)
public class RepairConfiguration {
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    TicketService ticketService(TicketRepository tickets, TechnicianRepository technicians, Clock clock,
                                SlaProperties sla) {
        return new TicketService(tickets, technicians, clock, sla.normal(), sla.urgent());
    }

    @Bean
    WorkloadService workloadService(TicketRepository tickets, Clock clock) {
        return new WorkloadService(tickets, clock);
    }

    @Bean
    CsvReportWriter csvReportWriter(@Value("${repair.report.directory}") String directory) {
        return new CsvReportWriter(Path.of(directory));
    }
}
