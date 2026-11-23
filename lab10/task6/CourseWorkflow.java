package lab10.task6;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

public final class CourseWorkflow {
    public String loadCard(Duration budget, long courseDelay, long enrollmentDelay, long cardDelay, boolean failCourse)
            throws InterruptedException, ExecutionException, TimeoutException {
        Deadline deadline = new Deadline(budget);
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        List<Future<?>> tasks = new ArrayList<>();
        try (executor) {
            try {
                System.out.println("Запуск курса, остаток мс: " + TimeUnit.NANOSECONDS.toMillis(deadline.remainingNanos()));
                Future<Course> course = executor.submit(new CourseLoadTask(courseDelay, failCourse));
                tasks.add(course);
                System.out.println("Запуск записей, остаток мс: " + TimeUnit.NANOSECONDS.toMillis(deadline.remainingNanos()));
                Future<Integer> enrollments = executor.submit(new EnrollmentCountTask(enrollmentDelay));
                tasks.add(enrollments);
                Course loadedCourse = course.get(deadline.remainingNanos(), TimeUnit.NANOSECONDS);
                int count = enrollments.get(deadline.remainingNanos(), TimeUnit.NANOSECONDS);
                System.out.println("Запуск сборки, остаток мс: " + TimeUnit.NANOSECONDS.toMillis(deadline.remainingNanos()));
                Future<String> card = executor.submit(new CardTask(loadedCourse, count, cardDelay));
                tasks.add(card);
                return card.get(deadline.remainingNanos(), TimeUnit.NANOSECONDS);
            } finally {
                tasks.forEach(task -> task.cancel(true));
                executor.shutdownNow();
            }
        } finally {
            System.out.println("Дождались подзадач, executor завершён: " + executor.isTerminated());
        }
    }
}
