package lab10.task4;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.Callable;

public final class CourseReadTask implements Callable<String> {
    private final Path file;

    public CourseReadTask(Path file) { this.file = file; }

    @Override
    public String call() throws IOException, InterruptedException {
        if (Thread.interrupted()) { throw new InterruptedException("Чтение отменено"); }
        System.out.println("Чтение файла: " + Thread.currentThread());
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            List<String> courses = new ArrayList<>();
            String line;
            while ((line = reader.readLine()) != null) {
                if (Thread.interrupted()) { throw new InterruptedException("Чтение прервано"); }
                courses.add(line);
            }
            return String.join("; ", courses);
        }
    }
}
