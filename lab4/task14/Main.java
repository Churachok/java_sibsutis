package lab4.task14;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        Importer importer = new Importer();
        importer.load(new StringReader("JAVA-101;Основы Java\n"));
        try {
            importer.load(new StringReader("SQL-101;SQL\nиспорченная строка\n"));
        } catch (MalformedRecord e) {
            System.out.println(e.getMessage() + ". Обработано: " + e.processed());
        }
        System.out.println("Опубликовано: " + importer.courses());
    }
}

record Course(String code, String title) {}

class MalformedRecord extends IOException {
    private final int processed;

    MalformedRecord(int processed) {
        super("Неверная запись на строке " + (processed + 1));
        this.processed = processed;
    }

    int processed() {
        return processed;
    }
}

class Importer {
    private List<Course> courses = List.of();

    int load(Reader source) throws IOException {
        List<Course> pending = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(source)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split(";", -1);
                if (fields.length != 2 || fields[0].isBlank() || fields[1].isBlank()) {
                    throw new MalformedRecord(pending.size());
                }
                pending.add(new Course(fields[0], fields[1]));
            }
        }
        courses = List.copyOf(pending);
        return courses.size();
    }

    List<Course> courses() {
        return courses;
    }
}
