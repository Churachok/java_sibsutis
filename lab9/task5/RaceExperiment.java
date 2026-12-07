package lab9.task5;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class RaceExperiment implements AutoCloseable {
    private final ExecutorService executor = Executors.newFixedThreadPool(2,
        Thread.ofPlatform().name("deterministic-race-", 1).factory());
    private final List<Future<Boolean>> tasks = new ArrayList<>();
    private final CountDownLatch start = new CountDownLatch(1);

    public RaceOutcome run() throws Exception {
        CountDownLatch ready = new CountDownLatch(2);
        CyclicBarrier bothRead = new CyclicBarrier(2);
        RacyInventory inventory = new RacyInventory(1, () -> await(bothRead));
        for (int i = 0; i < 2; i++) {
            tasks.add(executor.submit(() -> {
                ready.countDown();
                if (!start.await(2, TimeUnit.SECONDS)) {
                    throw new TimeoutException("Сигнал старта не получен");
                }
                return inventory.reserve();
            }));
        }
        if (!ready.await(2, TimeUnit.SECONDS)) {
            throw new TimeoutException("Потоки не готовы к старту");
        }
        start.countDown();
        int accepted = 0;
        for (Future<Boolean> task : tasks) {
            if (task.get(2, TimeUnit.SECONDS)) {
                accepted++;
            }
        }
        return new RaceOutcome(accepted, inventory.remaining());
    }

    private void await(CyclicBarrier barrier) {
        try {
            barrier.await(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Протокол прерван", e);
        } catch (BrokenBarrierException | TimeoutException e) {
            throw new IllegalStateException("Нарушен протокол одновременного чтения", e);
        }
    }

    public boolean isTerminated() {
        return executor.isTerminated();
    }

    @Override
    public void close() {
        start.countDown();
        tasks.forEach(task -> task.cancel(true));
        executor.shutdown();
        boolean interrupted = false;
        boolean forced = false;
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
        try {
            while (!executor.isTerminated()) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    if (forced) {
                        throw new IllegalStateException("Executor теста не завершился");
                    }
                    executor.shutdownNow();
                    forced = true;
                    deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
                    continue;
                }
                try {
                    executor.awaitTermination(remaining, TimeUnit.NANOSECONDS);
                } catch (InterruptedException e) {
                    interrupted = true;
                    executor.shutdownNow();
                }
            }
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
