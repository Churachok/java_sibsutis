package ru.sibsutis.repair.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import ru.sibsutis.repair.domain.Priority;
import ru.sibsutis.repair.domain.Ticket;
import ru.sibsutis.repair.domain.TicketStatus;

public class TicketService {
    private final TicketRepository tickets;
    private final TechnicianRepository technicians;
    private final Clock clock;
    private final Duration normalRepairTime;
    private final Duration urgentRepairTime;

    public TicketService(TicketRepository tickets, TechnicianRepository technicians, Clock clock,
                         Duration normalRepairTime, Duration urgentRepairTime) {
        this.tickets = tickets;
        this.technicians = technicians;
        this.clock = clock;
        this.normalRepairTime = normalRepairTime;
        this.urgentRepairTime = urgentRepairTime;
    }

    public Ticket create(String deviceName, String issueDescription, Priority priority) {
        if (deviceName == null || deviceName.isBlank() || issueDescription == null || issueDescription.isBlank()) {
            throw new InvalidRequestException("deviceName and issueDescription are required");
        }
        Priority actualPriority = priority == null ? Priority.NORMAL : priority;
        Duration repairTime = actualPriority == Priority.URGENT ? urgentRepairTime : normalRepairTime;
        Ticket ticket = Ticket.receive(tickets.nextId(), deviceName, issueDescription, actualPriority,
                clock.instant(), repairTime);
        tickets.add(ticket);
        return ticket;
    }

    public Ticket findById(long id) {
        return tickets.findById(id).orElseThrow(() -> new TicketNotFoundException(id));
    }

    public List<Ticket> findAll(TicketStatus status, Priority priority, boolean overdueOnly) {
        Instant now = clock.instant();
        return tickets.findAll().stream()
                .filter(ticket -> status == null || ticket.status() == status)
                .filter(ticket -> priority == null || ticket.priority() == priority)
                .filter(ticket -> !overdueOnly || ticket.isOverdue(now))
                .sorted(Comparator.comparing(Ticket::priority)
                        .thenComparing(Ticket::receivedAt)
                        .thenComparingLong(Ticket::id))
                .toList();
    }

    public Ticket changeStatus(long id, TicketStatus status, Long technicianId, String resolution) {
        if (status == null) {
            throw new InvalidRequestException("status is required");
        }
        if (status == TicketStatus.IN_PROGRESS && technicianId == null) {
            throw new InvalidRequestException("technicianId is required for IN_PROGRESS");
        }
        if (status == TicketStatus.READY && (resolution == null || resolution.isBlank())) {
            throw new InvalidRequestException("resolution is required for READY");
        }

        return tickets.update(id, ticket -> {
            Ticket updated = ticket.changeStatus(status, technicianId, resolution);
            if (status == TicketStatus.IN_PROGRESS && !technicians.existsById(technicianId)) {
                throw new TechnicianNotFoundException(technicianId);
            }
            return updated;
        }).orElseThrow(() -> new TicketNotFoundException(id));
    }
}
