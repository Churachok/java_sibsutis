package lab9.task6;

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

public record EnrollmentSnapshot(int capacity, Set<String> students) {
    public EnrollmentSnapshot {
        if (capacity < 1 || students.size() > capacity) {
            throw new IllegalArgumentException("Нарушен предел мест");
        }
        students = Collections.unmodifiableSet(new TreeSet<>(students));
    }

    public int availableSeats() {
        return capacity - students.size();
    }
}
