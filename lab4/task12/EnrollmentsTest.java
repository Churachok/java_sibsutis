package lab4.task12;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.Random.class)
class EnrollmentsTest {
    @Test
    void addsEnrollmentAndChecksItsFields() {
        Enrollments enrollments = new Enrollments();
        enrollments.add(new Enrollment("Анна", "JAVA-101"));

        assertEquals(1, enrollments.all().size());
        Enrollment entry = enrollments.all().getFirst();
        assertEquals("Анна", entry.student());
        assertEquals("JAVA-101", entry.course());
    }

    @Test
    void refusesDuplicateEnrollment() {
        Enrollments enrollments = new Enrollments();
        enrollments.add(new Enrollment("Анна", "JAVA-101"));

        assertFalse(enrollments.add(new Enrollment("Анна", "JAVA-101")));
        assertEquals(1, enrollments.all().size());
    }

    @Test
    void newInstanceStartsEmpty() {
        Enrollments first = new Enrollments();
        first.add(new Enrollment("Анна", "JAVA-101"));

        assertTrue(new Enrollments().all().isEmpty());
    }

    @Test
    void savesToSpecifiedPath(@TempDir Path directory) throws IOException {
        Enrollments enrollments = new Enrollments();
        enrollments.add(new Enrollment("Анна", "JAVA-101"));
        Path file = directory.resolve("enrollments.csv");

        enrollments.save(file);

        assertEquals(List.of("Анна,JAVA-101"), Files.readAllLines(file));
    }
}
