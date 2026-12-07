package lab9.task1;

import java.util.Objects;

public final class UnsafeCounter implements Counter {
    private final Runnable afterRead;
    private final Runnable afterWrite;
    private int counter;

    public UnsafeCounter() {
        this(() -> {}, () -> {});
    }

    public UnsafeCounter(Runnable afterRead, Runnable afterWrite) {
        this.afterRead = Objects.requireNonNull(afterRead);
        this.afterWrite = Objects.requireNonNull(afterWrite);
    }

    @Override
    public void increment() {
        int current = counter;
        afterRead.run();
        int next = current + 1;
        counter = next;
        afterWrite.run();
    }

    @Override
    public int value() {
        return counter;
    }
}
