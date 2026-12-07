package lab9.task4;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class ExecutorBackend implements ProcessingBackend {
    private final NamedThreadFactory factory = new NamedThreadFactory("applications-pool");
    private final ExecutorService executor;

    public ExecutorBackend(int workers) {
        executor = Executors.newFixedThreadPool(workers, factory);
    }

    @Override
    public void execute(Runnable task) {
        executor.execute(task);
    }

    @Override
    public List<String> workerNames() {
        return factory.names();
    }

    @Override
    public void close() {
        executor.shutdown();
        boolean interrupted = false;
        boolean forced = false;
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(1);
        try {
            while (!executor.isTerminated()) {
                long remaining = deadline - System.nanoTime();
                if (remaining <= 0) {
                    if (forced) {
                        throw new IllegalStateException("Пул обработки не завершился после shutdownNow");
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
