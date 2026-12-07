package lab9.task6;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

public final class AtomicCourse implements CourseEnrollment {
    private final AtomicReference<EnrollmentSnapshot> state;

    public AtomicCourse(int capacity) {
        state = new AtomicReference<>(new EnrollmentSnapshot(
            CourseEnrollment.requireCapacity(capacity), Set.of()));
    }

    @Override
    public EnrollmentDecision enroll(String student) {
        CourseEnrollment.requireStudent(student);
        while (true) {
            EnrollmentSnapshot current = state.get();
            if (current.students().contains(student)) {
                return EnrollmentDecision.ALREADY_ENROLLED;
            }
            if (current.availableSeats() == 0) {
                return EnrollmentDecision.NO_SEATS;
            }
            Set<String> updated = new HashSet<>(current.students());
            updated.add(student);
            EnrollmentSnapshot next = new EnrollmentSnapshot(current.capacity(), updated);
            if (state.compareAndSet(current, next)) {
                return EnrollmentDecision.ENROLLED;
            }
        }
    }

    @Override
    public EnrollmentSnapshot snapshot() {
        return state.get();
    }
}
