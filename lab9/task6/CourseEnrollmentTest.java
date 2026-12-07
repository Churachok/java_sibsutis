package lab9.task6;

import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Collections;
import java.util.List;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(15)
class CourseEnrollmentTest {
    static Stream<IntFunction<CourseEnrollment>> implementations() {
        return Stream.of(LockedCourse::new, AtomicCourse::new, ConcurrentCourse::new);
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void concurrentRequestsNeverOversell(IntFunction<CourseEnrollment> factory) throws Exception {
        List<String> applicants = IntStream.range(0, 400).mapToObj(i -> "S" + i % 80).toList();
        for (int round = 0; round < 10; round++) {
            CourseEnrollment course = factory.apply(15);
            EnrollmentReport result = new EnrollmentExperiment().run(course, applicants);
            assertEquals(15, result.enrolled());
            assertEquals(result.enrolled(), result.snapshot().students().size());
            assertEquals(0, result.snapshot().availableSeats());
            assertEquals(applicants.size(), result.enrolled() + result.duplicates() + result.rejected());
        }
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void duplicateStudentOccupiesOnlyOneSeat(IntFunction<CourseEnrollment> factory) throws Exception {
        CourseEnrollment course = factory.apply(10);
        EnrollmentReport result = new EnrollmentExperiment().run(course, Collections.nCopies(100, "Анна"));
        assertEquals(1, result.enrolled());
        assertEquals(99, result.duplicates());
        assertEquals(9, result.snapshot().availableSeats());
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void refusalAndInvalidInputPreserveState(IntFunction<CourseEnrollment> factory) {
        CourseEnrollment course = factory.apply(1);
        assertEquals(EnrollmentDecision.ENROLLED, course.enroll("Анна"));
        EnrollmentSnapshot before = course.snapshot();
        assertEquals(EnrollmentDecision.ALREADY_ENROLLED, course.enroll("Анна"));
        assertEquals(before, course.snapshot());
        assertEquals(EnrollmentDecision.NO_SEATS, course.enroll("Иван"));
        assertEquals(before, course.snapshot());
        assertThrows(IllegalArgumentException.class, () -> course.enroll(" "));
        assertThrows(NullPointerException.class, () -> course.enroll(null));
        assertEquals(before, course.snapshot());
        assertThrows(UnsupportedOperationException.class, () -> before.students().clear());
        assertThrows(IllegalArgumentException.class, () -> factory.apply(0));
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void oneLastSeatHasExactlyOneWinner(IntFunction<CourseEnrollment> factory) throws Exception {
        CourseEnrollment course = factory.apply(1);
        List<String> applicants = IntStream.range(0, 100).mapToObj(i -> "S" + i).toList();
        EnrollmentReport result = new EnrollmentExperiment().run(course, applicants);
        assertEquals(1, result.enrolled());
        assertEquals(99, result.rejected());
        assertEquals(1, result.snapshot().students().size());
    }
}
