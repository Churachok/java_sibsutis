package ru.sibsutis.repair.infrastructure.web;

import jakarta.validation.constraints.NotBlank;
import ru.sibsutis.repair.domain.Priority;

public record CreateTicketRequest(@NotBlank String deviceName, @NotBlank String issueDescription,
                                  Priority priority) {
}
