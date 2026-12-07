package lab9.task4;

import java.util.List;
import java.util.concurrent.TimeUnit;

public final class ThreadBackend implements ProcessingBackend {
    private final NamedThreadFactory factory = new NamedThreadFactory("applications-threads");
    private boolean closed;

    @Override
    public void execute(Runnable task) {
        if (closed) {
            throw new IllegalStateException("Потоки уже остановлены");
        }
        factory.newThread(task).start();
    }

    @Override
    public List<String> workerNames() {
        return factory.names();
    }

    @Override
    public void close() {
        closed = true;
        List<Thread> threads = factory.threads();
        threads.forEach(Thread::interrupt);
        boolean interrupted = Thread.interrupted();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
        try {
            for (Thread thread : threads) {
                while (thread.isAlive()) {
                    long remaining = deadline - System.nanoTime();
                    if (remaining <= 0) {
                        throw new IllegalStateException("Не завершился поток " + thread.getName());
                    }
                    try {
                        TimeUnit.NANOSECONDS.timedJoin(thread, remaining);
                    } catch (InterruptedException e) {
                        interrupted = true;
                    }
                }
            }
        } finally {
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
