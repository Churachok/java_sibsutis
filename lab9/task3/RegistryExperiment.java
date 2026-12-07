package lab9.task3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class RegistryExperiment {
    public List<Session> openConcurrently(SessionRegistry registry, String userId, int callers) throws Exception {
        if (callers < 1) {
            throw new IllegalArgumentException("Нужно хотя бы одно обращение");
        }
        int workers = Math.min(callers, 8);
        ExecutorService executor = Executors.newFixedThreadPool(workers,
            Thread.ofPlatform().name("sessions-", 1).factory());
        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Session>> tasks = new ArrayList<>();
        try {
            for (int i = 0; i < callers; i++) {
                tasks.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return registry.open(userId);
                }));
            }
            if (!ready.await(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Потоки реестра не запустились");
            }
            start.countDown();
            List<Session> result = new ArrayList<>();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
            for (Future<Session> task : tasks) {
                result.add(task.get(Math.max(1, deadline - System.nanoTime()), TimeUnit.NANOSECONDS));
            }
            return List.copyOf(result);
        } finally {
            start.countDown();
            tasks.forEach(task -> task.cancel(true));
            executor.shutdownNow();
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Потоки реестра не завершились");
            }
        }
    }
}
