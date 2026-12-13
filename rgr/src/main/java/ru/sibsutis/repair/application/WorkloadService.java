package ru.sibsutis.repair.application;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import ru.sibsutis.repair.domain.Ticket;
import ru.sibsutis.repair.domain.TicketStatus;

public class WorkloadService {
    private final TicketRepository tickets;
    private final Clock clock;

    public WorkloadService(TicketRepository tickets, Clock clock) {
        this.tickets = tickets;
        this.clock = clock;
    }

    public Workload getWorkload() {
        Instant now = clock.instant();
        List<Ticket> allTickets = tickets.findAll();
        Map<TicketStatus, Long> byStatus = allTickets.stream().collect(Collectors.groupingBy(
                Ticket::status, () -> new EnumMap<>(TicketStatus.class), Collectors.counting()));
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.putIfAbsent(status, 0L);
        }
        long overdueCount = allTickets.stream().filter(ticket -> ticket.isOverdue(now)).count();
        return new Workload(byStatus, overdueCount);
    }
}
