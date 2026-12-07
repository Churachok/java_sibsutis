package lab9.task1;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class BarrierStep implements Runnable {
    private final CyclicBarrier barrier;

    public BarrierStep(int parties) {
        barrier = new CyclicBarrier(parties);
    }

    @Override
    public void run() {
        try {
            barrier.await(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Ожидание барьера прервано", e);
        } catch (BrokenBarrierException | TimeoutException e) {
            throw new IllegalStateException("Потоки не встретились на барьере", e);
        }
    }
}
