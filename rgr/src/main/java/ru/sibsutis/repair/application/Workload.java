package ru.sibsutis.repair.application;

import java.util.Map;

import ru.sibsutis.repair.domain.TicketStatus;

public record Workload(Map<TicketStatus, Long> byStatus, long overdueCount) {
}
