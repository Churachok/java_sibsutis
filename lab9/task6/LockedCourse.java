package lab9.task6;

import java.util.HashSet;
import java.util.Set;

public final class LockedCourse implements CourseEnrollment {
    private final int capacity;
    private final Set<String> students = new HashSet<>();

    public LockedCourse(int capacity) {
        this.capacity = CourseEnrollment.requireCapacity(capacity);
    }

    @Override
    public synchronized EnrollmentDecision enroll(String student) {
        CourseEnrollment.requireStudent(student);
        if (students.contains(student)) {
            return EnrollmentDecision.ALREADY_ENROLLED;
        }
        if (students.size() == capacity) {
            return EnrollmentDecision.NO_SEATS;
        }
        students.add(student);
        return EnrollmentDecision.ENROLLED;
    }

    @Override
    public synchronized EnrollmentSnapshot snapshot() {
        return new EnrollmentSnapshot(capacity, students);
    }
}
