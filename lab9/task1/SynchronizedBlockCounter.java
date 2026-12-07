package lab9.task1;

public final class SynchronizedBlockCounter implements Counter {
    private final Object monitor = new Object();
    private int counter;

    @Override
    public void increment() {
        synchronized (monitor) {
            counter++;
        }
    }

    @Override
    public int value() {
        synchronized (monitor) {
            return counter;
        }
    }
}
