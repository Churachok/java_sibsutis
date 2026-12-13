package ru.sibsutis.repair.domain;

public class InvalidTransitionException extends RuntimeException {
    public InvalidTransitionException(TicketStatus from, TicketStatus to) {
        super("Cannot change ticket status from " + from + " to " + to);
    }
}
