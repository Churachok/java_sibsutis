package ru.sibsutis.repair.infrastructure.storage;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.UnaryOperator;

import org.springframework.stereotype.Repository;
import ru.sibsutis.repair.application.TicketRepository;
import ru.sibsutis.repair.domain.Ticket;

@Repository
public class InMemoryTicketRepository implements TicketRepository {
    private final ConcurrentHashMap<Long, Ticket> tickets = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public long nextId() {
        return ids.incrementAndGet();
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
        return List.copyOf(tickets.values());
    }

    @Override
    public Optional<Ticket> update(long id, UnaryOperator<Ticket> change) {
        return Optional.ofNullable(tickets.computeIfPresent(id, (key, ticket) -> change.apply(ticket)));
    }
}
