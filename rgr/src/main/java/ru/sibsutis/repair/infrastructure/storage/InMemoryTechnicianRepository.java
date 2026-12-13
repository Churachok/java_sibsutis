package ru.sibsutis.repair.infrastructure.storage;

import java.util.Map;

import org.springframework.stereotype.Repository;
import ru.sibsutis.repair.application.TechnicianRepository;

@Repository
public class InMemoryTechnicianRepository implements TechnicianRepository {
    private final Map<Long, String> technicians = Map.of(1L, "Ivan Petrov", 2L, "Anna Smirnova");

    @Override
    public boolean existsById(long id) {
        return technicians.containsKey(id);
    }
}
