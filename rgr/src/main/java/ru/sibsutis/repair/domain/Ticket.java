package ru.sibsutis.repair.domain;

import java.time.Duration;
import java.time.Instant;

public record Ticket(long id, String deviceName, String issueDescription, Priority priority,
                     TicketStatus status, Instant receivedAt, Instant dueAt, Long technicianId,
                     String resolution) {

    public static Ticket receive(long id, String deviceName, String issueDescription,
                                 Priority priority, Instant receivedAt, Duration repairTime) {
        return new Ticket(id, deviceName, issueDescription, priority, TicketStatus.RECEIVED,
                receivedAt, receivedAt.plus(repairTime), null, null);
    }

    public Ticket changeStatus(TicketStatus newStatus, Long assignedTechnicianId, String workDone) {
        TicketStatus nextStatus = switch (status) {
            case RECEIVED -> TicketStatus.IN_PROGRESS;
            case IN_PROGRESS -> TicketStatus.READY;
            case READY -> TicketStatus.ISSUED;
            case ISSUED -> null;
        };
        if (nextStatus == null || nextStatus != newStatus) {
            throw new InvalidTransitionException(status, newStatus);
        }

        Long newTechnicianId = newStatus == TicketStatus.IN_PROGRESS ? assignedTechnicianId : technicianId;
        String newResolution = newStatus == TicketStatus.READY ? workDone : resolution;
        return new Ticket(id, deviceName, issueDescription, priority, newStatus, receivedAt, dueAt,
                newTechnicianId, newResolution);
    }

    public boolean isOverdue(Instant now) {
        return (status == TicketStatus.RECEIVED || status == TicketStatus.IN_PROGRESS) && now.isAfter(dueAt);
    }
}
