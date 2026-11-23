package lab10.task3;

import java.util.List;
import java.util.concurrent.*;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException, TimeoutException {
        try (ExecutorService executor = Executors.newFixedThreadPool(3, Thread.ofPlatform().name("course-loader-", 0).factory())) {
            CourseBatch batch = new CourseBatch(executor, new CourseLoader());
            System.out.println("Исходный порядок [3, 1, 2]: " + batch.failFast(List.of(3, 1, 2)).get(2, TimeUnit.SECONDS));
            try {
                batch.failFast(List.of(1, 404, 2)).get(2, TimeUnit.SECONDS);
            } catch (ExecutionException e) {
                System.out.println("Fail-fast: весь запрос отклонён: " + e.getCause());
            }
            BatchResult partial = batch.partial(List.of(3, 404, 1, 405, 2)).get(2, TimeUnit.SECONDS);
            System.out.println("Частичный результат в исходном порядке: " + partial.courses());
            System.out.println("Ошибки с индексами от нуля: " + partial.errors());
            System.out.println("Пустой запрос: " + batch.partial(List.of()).get(2, TimeUnit.SECONDS));
        }
        System.out.println("allOf возвращает CompletableFuture<Void> и ждёт все futures. Типизированные результаты собираются из исходного списка после барьера.");
        System.out.println("Fail-fast завершает общий future при первой замеченной ошибке и отменяет остальные задачи через их Future.cancel(true).");
        System.out.println("CompletableFuture.cancel(true) сам по себе не прерывает вычисление. Поэтому сохранены отдельные Future от ExecutorService.submit.");
        System.out.println("При частичном результате handle сохраняет успех или ошибку каждой позиции, затем allOf ждёт все исходы.");
    }
}
