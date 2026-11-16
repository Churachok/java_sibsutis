package lab4.task15;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        PublicApi api = new PublicApi(new CourseHub());
        System.out.println(api.importCourses(new StringReader("JAVA-101;OPEN;1;JAVA-100\n")));
        System.out.println(api.importCourses(new StringReader("SQL-101;OPEN;много;-\n")));
        System.out.println(api.enroll(new Application("Анна", "JAVA-101", Set.of())));
        Application application = new Application("Анна", "JAVA-101", Set.of("JAVA-100"));
        System.out.println(api.enroll(application));
        System.out.println(api.enroll(application));
        System.out.println("Парсер ловит только ошибки преобразования полей, сохраняет причину и номер строки.");
        System.out.println("Импорт закрывает Reader и переводит IOException в ImportUnavailable. Публикация только после закрытия.");
        System.out.println("API переводит InvalidCourse и ImportUnavailable в стабильные коды. Отказы зачисления возвращаются значением.");
        System.out.println("Общий catch (Exception) скрыл бы ошибки программы и выдал бы клиенту неверный код.");
    }
}

enum Status { OPEN, CLOSED }

enum ErrorCode {
    INVALID_COURSE_DATA, IMPORT_UNAVAILABLE, INVALID_APPLICATION, COURSE_NOT_FOUND,
    COURSE_CLOSED, ALREADY_APPLIED, NO_SEATS, PREREQUISITE_REQUIRED
}

sealed interface Result<T> permits Success, Failure {}
record Success<T>(T value) implements Result<T> {}
record Failure<T>(ErrorCode code) implements Result<T> {}

record Course(String code, Status status, int seats, String prerequisite) {}

record Application(String student, String courseCode, Set<String> completedCourses) {
    Application {
        Objects.requireNonNull(student);
        Objects.requireNonNull(courseCode);
        completedCourses = Set.copyOf(completedCourses);
    }
}

record Enrollment(String student, String courseCode) {}

class InvalidCourse extends Exception {
    private final int line;

    InvalidCourse(int line, String message) {
        this(line, message, null);
    }

    InvalidCourse(int line, String message, Throwable cause) {
        super(message, cause);
        this.line = line;
    }

    int line() {
        return line;
    }
}

class ImportUnavailable extends Exception {
    ImportUnavailable(IOException cause) {
        super("Ошибка чтения или закрытия источника", cause);
    }
}

class CourseHub {
    private final Map<String, Course> courses = new HashMap<>();
    private final Set<Enrollment> enrollments = new HashSet<>();

    int importCourses(Reader source) throws InvalidCourse, ImportUnavailable {
        Objects.requireNonNull(source);
        Map<String, Course> pending = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(source)) {
            String line;
            int number = 0;
            while ((line = reader.readLine()) != null) {
                Course course = parse(line, ++number);
                if (courses.containsKey(course.code()) || pending.putIfAbsent(course.code(), course) != null) {
                    throw new InvalidCourse(number, "Повтор кода курса");
                }
            }
        } catch (IOException e) {
            throw new ImportUnavailable(e);
        }
        courses.putAll(pending);
        return pending.size();
    }

    private Course parse(String line, int number) throws InvalidCourse {
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new InvalidCourse(number, "Нужно четыре поля");
        }
        String code = fields[0];
        String prerequisite = fields[3];
        if (!validCode(code) || (!prerequisite.equals("-") && !validCode(prerequisite))) {
            throw new InvalidCourse(number, "Неверный код курса или пререквизита");
        }
        int seats;
        try {
            seats = Integer.parseInt(fields[2]);
        } catch (NumberFormatException e) {
            throw new InvalidCourse(number, "Количество мест должно быть целым числом", e);
        }
        if (seats < 0) {
            throw new InvalidCourse(number, "Количество мест не может быть отрицательным");
        }
        Status status;
        try {
            status = Status.valueOf(fields[1]);
        } catch (IllegalArgumentException e) {
            throw new InvalidCourse(number, "Неизвестный статус курса", e);
        }
        return new Course(code, status, seats, prerequisite);
    }

    private boolean validCode(String code) {
        return code.matches("[A-Z]{2,10}-[0-9]{3}");
    }

    Result<Enrollment> enroll(Application application) {
        if (application.student().isBlank() || !validCode(application.courseCode())) {
            return new Failure<>(ErrorCode.INVALID_APPLICATION);
        }
        Course course = courses.get(application.courseCode());
        if (course == null) {
            return new Failure<>(ErrorCode.COURSE_NOT_FOUND);
        }
        if (course.status() == Status.CLOSED) {
            return new Failure<>(ErrorCode.COURSE_CLOSED);
        }
        Enrollment enrollment = new Enrollment(application.student(), course.code());
        if (enrollments.contains(enrollment)) {
            return new Failure<>(ErrorCode.ALREADY_APPLIED);
        }
        if (course.seats() == 0) {
            return new Failure<>(ErrorCode.NO_SEATS);
        }
        if (!course.prerequisite().equals("-") && !application.completedCourses().contains(course.prerequisite())) {
            return new Failure<>(ErrorCode.PREREQUISITE_REQUIRED);
        }
        enrollments.add(enrollment);
        courses.put(course.code(), new Course(course.code(), course.status(), course.seats() - 1, course.prerequisite()));
        return new Success<>(enrollment);
    }
}

record PublicApi(CourseHub hub) {
    PublicApi {
        Objects.requireNonNull(hub);
    }

    Result<Integer> importCourses(Reader source) {
        try {
            return new Success<>(hub.importCourses(source));
        } catch (InvalidCourse e) {
            return new Failure<>(ErrorCode.INVALID_COURSE_DATA);
        } catch (ImportUnavailable e) {
            return new Failure<>(ErrorCode.IMPORT_UNAVAILABLE);
        }
    }

    Result<Enrollment> enroll(Application application) {
        return hub.enroll(application);
    }
}
