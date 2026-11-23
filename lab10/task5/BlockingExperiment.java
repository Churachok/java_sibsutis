package lab10.task5;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class BlockingExperiment {
    public ExperimentResult run(String mode, int count, int waitMillis, int poolSize) throws InterruptedException, ExecutionException {
        AtomicInteger active = new AtomicInteger();
        AtomicInteger peak = new AtomicInteger();
        ExecutorService executor = switch (mode) {
            case "platform" -> Executors.newFixedThreadPool(poolSize);
            case "virtual" -> Executors.newVirtualThreadPerTaskExecutor();
            default -> throw new IllegalArgumentException("Неизвестный executor: " + mode);
        };
        try (executor) {
            warmup(executor, active, peak);
            peak.set(0);
            List<Future<Integer>> futures = new ArrayList<>(count);
            try (ResourceMonitor monitor = new ResourceMonitor()) {
                long cpuBefore = cpuNanos();
                long start = System.nanoTime();
                try {
                    for (int i = 0; i < count; i++) { futures.add(executor.submit(new WaitingTask(waitMillis, active, peak))); }
                    int completed = 0;
                    for (Future<Integer> future : futures) { completed += future.get(); }
                    long elapsed = System.nanoTime() - start;
                    long cpuAfter = cpuNanos();
                    double cpuMillis = cpuBefore < 0 || cpuAfter < 0 ? -1 : (cpuAfter - cpuBefore) / 1000000.0;
                    if (completed != count || active.get() != 0) { throw new AssertionError("Не все задачи завершились"); }
                    return new ExperimentResult(mode, completed, elapsed / 1000000.0, cpuMillis, peak.get(), monitor.snapshot());
                } finally {
                    futures.forEach(future -> future.cancel(true));
                }
            }
        }
    }

    private void warmup(ExecutorService executor, AtomicInteger active, AtomicInteger peak) throws InterruptedException, ExecutionException {
        List<Future<Integer>> futures = new ArrayList<>();
        try {
            for (int i = 0; i < 128; i++) { futures.add(executor.submit(new WaitingTask(2, active, peak))); }
            for (Future<Integer> future : futures) { future.get(); }
        } finally {
            futures.forEach(future -> future.cancel(true));
        }
    }

    private long cpuNanos() {
        return ProcessHandle.current().info().totalCpuDuration().map(Duration::toNanos).orElse(-1L);
    }
}
