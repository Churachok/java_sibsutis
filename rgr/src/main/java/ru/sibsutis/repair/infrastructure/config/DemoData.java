package ru.sibsutis.repair.infrastructure.config;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import ru.sibsutis.repair.application.TicketRepository;
import ru.sibsutis.repair.application.TicketService;
import ru.sibsutis.repair.domain.Priority;
import ru.sibsutis.repair.domain.Ticket;
import ru.sibsutis.repair.domain.TicketStatus;

@Component
public class DemoData implements ApplicationRunner {
    private final TicketRepository tickets;
    private final TicketService service;
    private final Clock clock;
    private final SlaProperties sla;

    public DemoData(TicketRepository tickets, TicketService service, Clock clock, SlaProperties sla) {
        this.tickets = tickets;
        this.service = service;
        this.clock = clock;
        this.sla = sla;
    }

    @Override
    public void run(ApplicationArguments args) {
        Instant phoneReceivedAt = clock.instant().minus(sla.urgent()).minus(Duration.ofHours(1));
        tickets.add(Ticket.receive(tickets.nextId(), "Phone", "Broken screen", Priority.URGENT,
                phoneReceivedAt, sla.urgent()));

        Ticket laptop = service.create("Laptop", "Will not charge", Priority.NORMAL);
        service.changeStatus(laptop.id(), TicketStatus.IN_PROGRESS, 1L, null);

        Ticket tablet = service.create("Tablet", "Battery drains quickly", Priority.NORMAL);
        service.changeStatus(tablet.id(), TicketStatus.IN_PROGRESS, 2L, null);
        service.changeStatus(tablet.id(), TicketStatus.READY, null, "Replaced the battery");
    }
}
