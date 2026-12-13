package ru.sibsutis.repair.infrastructure.web;

import org.springframework.stereotype.Component;
import ru.sibsutis.repair.domain.Ticket;

@Component
public class TicketDtoMapper {
    public TicketDto toDto(Ticket ticket) {
        return new TicketDto(ticket.id(), ticket.deviceName(), ticket.issueDescription(), ticket.priority(),
                ticket.status(), ticket.receivedAt(), ticket.dueAt(), ticket.technicianId(), ticket.resolution());
    }
}
