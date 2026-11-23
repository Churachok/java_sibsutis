package lab10.task2;

import java.util.List;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException, TimeoutException {
        StageLogger logger = new StageLogger();
        try (ExecutorService executor = Executors.newFixedThreadPool(2, Thread.ofPlatform().name("course-io-", 0).factory())) {
            System.out.println("supplyAsync использует явно переданный executor course-io с двумя platform threads.");
            CourseService courses = new CourseService(executor, logger);
            CompletableFuture<Void> card = courses.load(1)
                .thenApply(new CourseFormatter(logger))
                .thenAccept(new CoursePrinter(logger));
            card.get(2, TimeUnit.SECONDS);

            UserService users = new UserService(executor, logger);
            EnrollmentService enrollments = new EnrollmentService(executor, logger);
            CompletableFuture<List<Enrollment>> result = users.load(7).thenCompose(enrollments::load);
            System.out.println("Записи: " + result.get(2, TimeUnit.SECONDS));
        }
        System.out.println("thenApply и thenAccept без Async не выбирают новый executor. Стадия может выполняться в завершающем потоке или при присоединении к уже готовому результату в вызывающем потоке; фактические потоки напечатаны выше.");
        System.out.println("thenApply преобразует T в U. Если U — CompletableFuture<List<Enrollment>>, получается вложенный future.");
        System.out.println("thenCompose объединяет зависимую асинхронную операцию в плоский CompletableFuture<List<Enrollment>>.");
        System.out.println("Для переноса стадии в заданный пул нужны thenApplyAsync или thenAcceptAsync с явным executor.");
    }
}
