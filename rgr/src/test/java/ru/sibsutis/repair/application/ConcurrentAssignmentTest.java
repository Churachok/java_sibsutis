package ru.sibsutis.repair.application;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import ru.sibsutis.repair.domain.InvalidTransitionException;
import ru.sibsutis.repair.domain.Ticket;
import ru.sibsutis.repair.domain.TicketStatus;
import ru.sibsutis.repair.infrastructure.storage.InMemoryTechnicianRepository;
import ru.sibsutis.repair.infrastructure.storage.InMemoryTicketRepository;

import static org.assertj.core.api.Assertions.assertThat;

class ConcurrentAssignmentTest {
    @Test
    void savesOnlyTheWinningTechnician() throws Exception {
        TicketService service = new TicketService(new InMemoryTicketRepository(), new InMemoryTechnicianRepository(),
                Clock.systemUTC(), Duration.ofHours(48), Duration.ofHours(8));
        long id = service.create("Phone", "No sound", null).id();
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Optional<Long>> first = executor.submit(() -> assign(service, id, 1L, ready, start));
            Future<Optional<Long>> second = executor.submit(() -> assign(service, id, 2L, ready, start));
            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            Optional<Long> firstResult = first.get(5, TimeUnit.SECONDS);
            Optional<Long> secondResult = second.get(5, TimeUnit.SECONDS);
            long winner = firstResult.isPresent() ? 1L : 2L;
            assertThat(Stream.of(firstResult, secondResult).flatMap(Optional::stream).toList())
                    .containsExactly(winner);

            Ticket saved = service.findById(id);
            assertThat(saved.status()).isEqualTo(TicketStatus.IN_PROGRESS);
            assertThat(saved.technicianId()).isEqualTo(winner);
        } finally {
            executor.shutdownNow();
        }
    }

    private Optional<Long> assign(TicketService service, long id, long technicianId,
                                  CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        assertThat(start.await(5, TimeUnit.SECONDS)).isTrue();
        try {
            return Optional.of(service.changeStatus(id, TicketStatus.IN_PROGRESS, technicianId, null).technicianId());
        } catch (InvalidTransitionException exception) {
            return Optional.empty();
        }
    }
}
