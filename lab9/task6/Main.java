package lab9.task6;

import java.util.List;
import java.util.stream.IntStream;

public class Main {
    public static void main(String[] args) throws Exception {
        List<String> applicants = IntStream.range(0, 200)
            .mapToObj(i -> "Студент-" + i % 50).toList();
        for (CourseEnrollment course : List.of(new LockedCourse(10), new AtomicCourse(10), new ConcurrentCourse(10))) {
            EnrollmentReport report = new EnrollmentExperiment().run(course, applicants);
            System.out.println(course.getClass().getSimpleName() + ": " + report);
            if (report.enrolled() != 10 || report.snapshot().students().size() != 10) {
                throw new AssertionError("Нарушен предел мест или потеряна успешная запись");
            }
        }
        System.out.println("Инварианты: записей не больше capacity, студент уникален, отказ не меняет состояние.");
        System.out.println("LockedCourse: один монитор this защищает всю операцию. Простой алгоритм, но запросы выполняются по очереди.");
        System.out.println("AtomicCourse: CAS меняет целиком неизменяемый снимок; при конфликте повторяет попытку. Нужны копии множества.");
        System.out.println("ConcurrentCourse: compute объединяет проверку и добавление одного студента; Semaphore атомарно ограничивает места.");
        System.out.println("Одна ConcurrentHashMap с отдельными size и put не защитила бы общую вместимость.");
        System.out.println("Снимок ConcurrentCourse слабосогласован во время записи; после завершения всех Future он точен. В остальных вариантах снимок согласован сразу.");
    }
}
