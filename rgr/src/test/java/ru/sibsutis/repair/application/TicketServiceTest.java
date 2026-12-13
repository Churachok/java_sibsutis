package ru.sibsutis.repair.application;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;
import ru.sibsutis.repair.domain.InvalidTransitionException;
import ru.sibsutis.repair.domain.Priority;
import ru.sibsutis.repair.domain.Ticket;
import ru.sibsutis.repair.domain.TicketStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TicketServiceTest {
    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final Duration NORMAL_SLA = Duration.ofHours(48);
    private static final Duration URGENT_SLA = Duration.ofHours(8);

    private final TicketRepository tickets = new TestTicketRepository();
    private final TechnicianRepository technicians = id -> id == 1 || id == 2;
    private final TicketService service = serviceAt(NOW);

    @Test
    void setsBothDeadlinesUsingTheClock() {
        Ticket normal = service.create("Laptop", "No power", null);
        Ticket urgent = service.create("Phone", "Broken screen", Priority.URGENT);

        assertThat(normal.priority()).isEqualTo(Priority.NORMAL);
        assertThat(normal.receivedAt()).isEqualTo(NOW);
        assertThat(normal.dueAt()).isEqualTo(NOW.plus(NORMAL_SLA));
        assertThat(urgent.receivedAt()).isEqualTo(NOW);
        assertThat(urgent.dueAt()).isEqualTo(NOW.plus(URGENT_SLA));
    }

    @Test
    void countsOnlyOpenTicketsStrictlyAfterTheDeadline() {
        Ticket first = service.create("Phone", "No sound", Priority.URGENT);
        Ticket second = service.create("Laptop", "No power", Priority.URGENT);
        service.changeStatus(second.id(), TicketStatus.IN_PROGRESS, 1L, null);

        Instant deadline = first.dueAt();
        assertThat(workloadAt(deadline).overdueCount()).isZero();
        assertThat(workloadAt(deadline.plusNanos(1)).overdueCount()).isEqualTo(2);
        assertThat(serviceAt(deadline).findAll(null, null, true)).isEmpty();
        assertThat(serviceAt(deadline.plusNanos(1)).findAll(TicketStatus.RECEIVED, Priority.URGENT, true))
                .containsExactly(first);

        service.changeStatus(second.id(), TicketStatus.READY, null, "Fixed charger");
        assertThat(workloadAt(deadline.plusNanos(1)).overdueCount()).isEqualTo(1);
        service.changeStatus(second.id(), TicketStatus.ISSUED, null, null);
        assertThat(workloadAt(deadline.plusNanos(1)).overdueCount()).isEqualTo(1);
    }

    @Test
    void completesTheCycleAndKeepsTheTicket() {
        Ticket received = service.create("Phone", "Broken screen", null);
        assertThat(received.status()).isEqualTo(TicketStatus.RECEIVED);

        Ticket assigned = service.changeStatus(received.id(), TicketStatus.IN_PROGRESS, 2L, null);
        assertThat(assigned.status()).isEqualTo(TicketStatus.IN_PROGRESS);
        assertThat(assigned.technicianId()).isEqualTo(2L);

        Ticket ready = service.changeStatus(received.id(), TicketStatus.READY, null, "Replaced screen");
        assertThat(ready.status()).isEqualTo(TicketStatus.READY);
        assertThat(ready.technicianId()).isEqualTo(2L);

        Ticket issued = service.changeStatus(received.id(), TicketStatus.ISSUED, null, null);
        assertThat(issued.status()).isEqualTo(TicketStatus.ISSUED);
        assertThat(issued.technicianId()).isEqualTo(2L);
        assertThat(issued.resolution()).isEqualTo("Replaced screen");
        assertThat(issued.dueAt()).isEqualTo(received.dueAt());
        assertThat(service.findById(received.id())).isEqualTo(issued);
    }

    @Test
    void checksFieldsThenTicketAndTransitionThenTechnician() {
        Ticket ticket = service.create("Phone", "Broken screen", null);
        assertThatThrownBy(() -> service.changeStatus(-1, TicketStatus.READY, null, "  "))
                .isInstanceOf(InvalidRequestException.class);
        assertThatThrownBy(() -> service.changeStatus(-1, TicketStatus.IN_PROGRESS, 99L, null))
                .isInstanceOf(TicketNotFoundException.class);
        assertThatThrownBy(() -> service.changeStatus(ticket.id(), TicketStatus.ISSUED, null, null))
                .isInstanceOf(InvalidTransitionException.class);
        assertThatThrownBy(() -> service.changeStatus(ticket.id(), TicketStatus.IN_PROGRESS, 99L, null))
                .isInstanceOf(TechnicianNotFoundException.class);
        assertThat(service.findById(ticket.id())).isEqualTo(ticket);

        service.changeStatus(ticket.id(), TicketStatus.IN_PROGRESS, 1L, null);
        assertThatThrownBy(() -> service.changeStatus(ticket.id(), TicketStatus.IN_PROGRESS, 99L, null))
                .isInstanceOf(InvalidTransitionException.class);
    }

    @Test
    void combinesFiltersAndSortsByPriorityTimeAndId() {
        Ticket normal = serviceAt(NOW.minusSeconds(2)).create("Laptop", "No power", null);
        Ticket first = service.create("Phone", "Broken screen", Priority.URGENT);
        Ticket second = service.create("Tablet", "No sound", Priority.URGENT);
        Ticket earlier = serviceAt(NOW.minusSeconds(1)).create("Camera", "Blurred picture", Priority.URGENT);
        service.changeStatus(earlier.id(), TicketStatus.IN_PROGRESS, 2L, null);

        assertThat(service.findAll(null, null, false)).extracting(Ticket::id)
                .containsExactly(earlier.id(), first.id(), second.id(), normal.id());
        assertThat(service.findAll(TicketStatus.RECEIVED, Priority.URGENT, false)).containsExactly(first, second);
    }

    @Test
    void includesZerosForEveryStatus() {
        Workload report = workloadAt(NOW);

        assertThat(report.byStatus()).containsOnlyKeys(TicketStatus.values());
        assertThat(report.byStatus().values()).containsOnly(0L);
        assertThat(report.overdueCount()).isZero();
    }

    private TicketService serviceAt(Instant time) {
        return new TicketService(tickets, technicians, Clock.fixed(time, ZoneOffset.UTC), NORMAL_SLA, URGENT_SLA);
    }

    private Workload workloadAt(Instant time) {
        return new WorkloadService(tickets, Clock.fixed(time, ZoneOffset.UTC)).getWorkload();
    }

    private static class TestTicketRepository implements TicketRepository {
        private final LinkedHashMap<Long, Ticket> tickets = new LinkedHashMap<>();
        private long lastId;

        @Override
        public long nextId() {
            return ++lastId;
        }

        @Override
        public void add(Ticket ticket) {
            tickets.put(ticket.id(), ticket);
        }

        @Override
        public Optional<Ticket> findById(long id) {
            return Optional.ofNullable(tickets.get(id));
        }

        @Override
        public List<Ticket> findAll() {
            return List.copyOf(tickets.reversed().values());
        }

        @Override
        public Optional<Ticket> update(long id, UnaryOperator<Ticket> change) {
            return Optional.ofNullable(tickets.computeIfPresent(id, (key, ticket) -> change.apply(ticket)));
        }
    }
}
