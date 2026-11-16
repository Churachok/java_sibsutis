package lab4.task13;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnrollmentTest {
    @ParameterizedTest(name = "{0}, места={1}, пререквизит={2}, повтор={3} → {4}")
    @CsvSource(textBlock = """
        CLOSED, false, false, true,  COURSE_CLOSED
        OPEN,   false, false, true,  ALREADY_APPLIED
        OPEN,   false, false, false, NO_SEATS
        OPEN,   true,  false, false, PREREQUISITE_REQUIRED
        OPEN,   true,  true,  false, ACCEPTED
        """)
    void checksEachDecision(Status status, boolean seats, boolean prerequisite, boolean repeated, Decision expected) {
        assertEquals(expected, Enrollment.decide(status, seats, prerequisite, repeated));
    }
}
