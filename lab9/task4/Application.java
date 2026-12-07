package lab9.task4;

import java.util.Objects;

public record Application(int id, String student, String courseCode) implements QueueMessage {
    public Application {
        if (id < 1 || Objects.requireNonNull(student).isBlank()
            || Objects.requireNonNull(courseCode).isBlank()) {
            throw new IllegalArgumentException("Некорректная заявка");
        }
    }
}
