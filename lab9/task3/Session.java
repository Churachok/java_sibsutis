package lab9.task3;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record Session(String userId, UUID token, Instant createdAt) {
    public Session {
        if (Objects.requireNonNull(userId).isBlank()) {
            throw new IllegalArgumentException("Пользователь не указан");
        }
        Objects.requireNonNull(token);
        Objects.requireNonNull(createdAt);
    }
}
