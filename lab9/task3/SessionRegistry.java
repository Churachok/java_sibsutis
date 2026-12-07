package lab9.task3;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionRegistry {
    private final ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();

    public Session open(String userId) {
        requireUser(userId);
        return sessions.computeIfAbsent(userId,
            id -> new Session(id, UUID.randomUUID(), Instant.now()));
    }

    public Optional<Session> find(String userId) {
        return Optional.ofNullable(sessions.get(requireUser(userId)));
    }

    public boolean close(String userId, UUID token) {
        Objects.requireNonNull(token);
        Session current = sessions.get(requireUser(userId));
        return current != null && current.token().equals(token)
            && sessions.remove(userId, current);
    }

    public Map<String, Session> snapshot() {
        return Map.copyOf(sessions);
    }

    private String requireUser(String userId) {
        if (Objects.requireNonNull(userId).isBlank()) {
            throw new IllegalArgumentException("Пользователь не указан");
        }
        return userId;
    }
}
