package lab9.task4;

import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public final class NamedThreadFactory implements ThreadFactory {
    private static final AtomicInteger GROUPS = new AtomicInteger();
    private final ThreadFactory delegate;
    private final ConcurrentLinkedQueue<Thread> threads = new ConcurrentLinkedQueue<>();

    public NamedThreadFactory(String purpose) {
        delegate = Thread.ofPlatform()
            .name("task4-" + purpose + "-" + GROUPS.incrementAndGet() + "-worker-", 1).factory();
    }

    @Override
    public Thread newThread(Runnable task) {
        Thread thread = delegate.newThread(task);
        threads.add(thread);
        return thread;
    }

    public List<Thread> threads() {
        return List.copyOf(threads);
    }

    public List<String> names() {
        return threads.stream().map(Thread::getName).sorted().toList();
    }
}
