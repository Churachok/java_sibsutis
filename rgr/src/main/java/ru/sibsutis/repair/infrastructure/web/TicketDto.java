package ru.sibsutis.repair.infrastructure.web;

import java.time.Instant;

import ru.sibsutis.repair.domain.Priority;
import ru.sibsutis.repair.domain.TicketStatus;

public record TicketDto(long id, String deviceName, String issueDescription, Priority priority,
                        TicketStatus status, Instant receivedAt, Instant dueAt, Long technicianId,
                        String resolution) {
}
