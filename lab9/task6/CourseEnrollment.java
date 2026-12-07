package lab9.task6;

import java.util.Objects;

public interface CourseEnrollment {
    EnrollmentDecision enroll(String student);
    EnrollmentSnapshot snapshot();

    static String requireStudent(String student) {
        if (Objects.requireNonNull(student).isBlank()) {
            throw new IllegalArgumentException("Студент не указан");
        }
        return student;
    }

    static int requireCapacity(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Нужна положительная вместимость");
        }
        return capacity;
    }
}
