package lab10.task1;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.*;

public final class FutureDemo {
    public void run() throws IOException, InterruptedException {
        Path file = Files.createTempFile("lab10-task1-", ".txt");
        try {
            Files.writeString(file, "Java\nSQL\nStreams\n");
            try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
                printResult(executor.submit(new MessageTask()), 1, TimeUnit.SECONDS);
                printResult(executor.submit(new SumTask(10)), 1, TimeUnit.SECONDS);
                printResult(executor.submit(new SumTask(-1)), 1, TimeUnit.SECONDS);
                printResult(executor.submit(new SumTask(0)), 1, TimeUnit.SECONDS);
                CountDownLatch started = new CountDownLatch(1);
                CountDownLatch finished = new CountDownLatch(1);
                Future<?> longTask = executor.submit(new FileTask(file, started, finished));
                try {
                    if (!started.await(1, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Задача не начала чтение");
                    }
                    printResult(longTask, 80, TimeUnit.MILLISECONDS);
                } finally {
                    longTask.cancel(true);
                    if (!finished.await(1, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Задача не завершила очистку за отдельный бюджет 1 с");
                    }
                }
                executor.shutdown();
            }
            System.out.println("Пул завершён. После cancel дождались finally задачи, а не только состояния Future.");
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private void printResult(Future<?> future, long timeout, TimeUnit unit) throws InterruptedException {
        try {
            System.out.println("Результат: " + future.get(timeout, unit));
        } catch (TimeoutException e) {
            System.out.println("Истёк timeout ожидания; cancel(true): " + future.cancel(true));
        } catch (ExecutionException e) {
            System.out.println("Ошибка вычисления: " + e.getCause());
        } catch (CancellationException e) {
            System.out.println("Задача отменена");
        } catch (InterruptedException e) {
            future.cancel(true);
            throw e;
        }
    }
}
