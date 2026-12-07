package lab9.task1;

public final class SynchronizedMethodCounter implements Counter {
    private int counter;

    @Override
    public synchronized void increment() {
        counter++;
    }

    @Override
    public synchronized int value() {
        return counter;
    }
}
