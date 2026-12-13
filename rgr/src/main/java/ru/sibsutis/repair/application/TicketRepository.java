package ru.sibsutis.repair.application;

import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

import ru.sibsutis.repair.domain.Ticket;

public interface TicketRepository {
    long nextId();

    void add(Ticket ticket);

    Optional<Ticket> findById(long id);

    List<Ticket> findAll();

    Optional<Ticket> update(long id, UnaryOperator<Ticket> change);
}
