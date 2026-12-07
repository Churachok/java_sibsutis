package lab9.task2;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class VolatileCounterExperiment {
    public int run() throws Exception {
        VolatileCounter counter = new VolatileCounter();
        CyclicBarrier step = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2,
            Thread.ofPlatform().name("volatile-counter-", 1).factory());
        List<Future<?>> tasks = new ArrayList<>();
        try {
            for (int worker = 0; worker < 2; worker++) {
                tasks.add(executor.submit(() -> {
                    for (int i = 0; i < 100; i++) {
                        counter.increment(step);
                    }
                    return null;
                }));
            }
            for (Future<?> task : tasks) {
                task.get(3, TimeUnit.SECONDS);
            }
            return counter.value();
        } finally {
            tasks.forEach(task -> task.cancel(true));
            executor.shutdownNow();
            if (!executor.awaitTermination(2, TimeUnit.SECONDS)) {
                throw new IllegalStateException("Потоки эксперимента не завершились");
            }
        }
    }
}
