package lab10.task5;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;

public final class WaitingTask implements Callable<Integer> {
    private final int waitMillis;
    private final AtomicInteger active;
    private final AtomicInteger peak;

    public WaitingTask(int waitMillis, AtomicInteger active, AtomicInteger peak) {
        this.waitMillis = waitMillis;
        this.active = active;
        this.peak = peak;
    }

    @Override
    public Integer call() throws InterruptedException {
        int current = active.incrementAndGet();
        peak.accumulateAndGet(current, Math::max);
        try {
            Thread.sleep(waitMillis);
            return 1;
        } finally {
            active.decrementAndGet();
        }
    }
}
