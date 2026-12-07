package lab9.task2;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public abstract class StopWorker implements Runnable {
    private final CountDownLatch started = new CountDownLatch(1);
    private long operations;

    protected abstract boolean stopRequested();
    public abstract void requestStop();

    @Override
    public final void run() {
        long completed = 0;
        started.countDown();
        while (!stopRequested() && !Thread.currentThread().isInterrupted()) {
            completed++;
        }
        operations = completed;
    }

    public boolean awaitStart() throws InterruptedException {
        return started.await(2, TimeUnit.SECONDS);
    }

    public long operations() {
        return operations;
    }
}
