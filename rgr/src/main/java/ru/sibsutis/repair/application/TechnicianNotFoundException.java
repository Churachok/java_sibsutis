package ru.sibsutis.repair.application;

public class TechnicianNotFoundException extends RuntimeException {
    public TechnicianNotFoundException(long id) {
        super("Technician " + id + " was not found");
    }
}
