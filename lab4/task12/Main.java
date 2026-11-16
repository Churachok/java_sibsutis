package lab4.task12;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Enrollments enrollments = new Enrollments();
        enrollments.add(new Enrollment("Анна", "JAVA-101"));
        System.out.println(enrollments.all());
    }
}

record Enrollment(String student, String course) {}

class Enrollments {
    private final List<Enrollment> entries = new ArrayList<>();

    boolean add(Enrollment enrollment) {
        if (entries.contains(enrollment)) {
            return false;
        }
        entries.add(enrollment);
        return true;
    }

    List<Enrollment> all() {
        return List.copyOf(entries);
    }

    void save(Path file) throws IOException {
        List<String> lines = entries.stream()
            .map(entry -> entry.student() + "," + entry.course())
            .toList();
        Files.write(file, lines);
    }
}
