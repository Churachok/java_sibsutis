package lab9.task6;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;

public final class ConcurrentCourse implements CourseEnrollment {
    private final int capacity;
    private final Semaphore seats;
    private final ConcurrentHashMap<String, Enrollment> students = new ConcurrentHashMap<>();

    public ConcurrentCourse(int capacity) {
        this.capacity = CourseEnrollment.requireCapacity(capacity);
        seats = new Semaphore(capacity);
    }

    @Override
    public EnrollmentDecision enroll(String student) {
        Enrollment candidate = new Enrollment(student);
        Enrollment actual = students.compute(student, (key, existing) -> {
            if (existing != null) {
                return existing;
            }
            return seats.tryAcquire() ? candidate : null;
        });
        if (actual == candidate) {
            return EnrollmentDecision.ENROLLED;
        }
        return actual == null ? EnrollmentDecision.NO_SEATS : EnrollmentDecision.ALREADY_ENROLLED;
    }

    @Override
    public EnrollmentSnapshot snapshot() {
        return new EnrollmentSnapshot(capacity, Set.copyOf(students.keySet()));
    }
}
