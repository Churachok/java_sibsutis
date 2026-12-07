package lab9.task2;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;

public final class VolatileCounter {
    private volatile int counter;

    public void increment(CyclicBarrier step) throws Exception {
        int current = counter;
        step.await(2, TimeUnit.SECONDS);
        int next = current + 1;
        counter = next;
        step.await(2, TimeUnit.SECONDS);
    }

    public int value() {
        return counter;
    }
}
