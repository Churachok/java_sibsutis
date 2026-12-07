package lab9.task1;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class CounterExperiment {
    public int run(Counter counter, int workers, int increments) throws Exception {
        if (workers < 1 || increments < 1) {
            throw new IllegalArgumentException("Число потоков и операций должно быть положительным");
        }
        ExecutorService executor = Executors.newFixedThreadPool(workers,
            Thread.ofPlatform().name("counter-", 1).factory());
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> tasks = new ArrayList<>();
        try {
            for (int worker = 0; worker < workers; worker++) {
                tasks.add(executor.submit(() -> {
                    start.await();
                    for (int i = 0; i < increments; i++) {
                        if (Thread.currentThread().isInterrupted()) {
                            throw new InterruptedException("Подсчёт прерван");
                        }
                        counter.increment();
                    }
                    return null;
                }));
            }
            start.countDown();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            for (Future<?> task : tasks) {
                task.get(Math.max(1, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
            }
            return counter.value();
        } finally {
            start.countDown();
            tasks.forEach(task -> task.cancel(true));
            executor.shutdownNow();
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Потоки счётчика не завершились");
            }
        }
    }
}
