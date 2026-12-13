package ru.sibsutis.repair.infrastructure.web;

import jakarta.validation.constraints.NotNull;
import ru.sibsutis.repair.domain.TicketStatus;

public record ChangeStatusRequest(@NotNull TicketStatus status, Long technicianId, String resolution) {
}
