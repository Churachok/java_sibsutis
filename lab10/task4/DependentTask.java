package lab10.task4;

import java.util.concurrent.*;

public final class DependentTask implements Callable<String> {
    private final ExecutorService executor;
    private final CountDownLatch parentsStarted;
    private final CountDownLatch waitingForChildren;

    public DependentTask(ExecutorService executor, CountDownLatch parentsStarted, CountDownLatch waitingForChildren) {
        this.executor = executor;
        this.parentsStarted = parentsStarted;
        this.waitingForChildren = waitingForChildren;
    }

    @Override
    public String call() throws InterruptedException, ExecutionException {
        parentsStarted.countDown();
        parentsStarted.await();
        Future<String> child = executor.submit(() -> "Загружен курс Java");
        try {
            waitingForChildren.countDown();
            return child.get();
        } finally {
            child.cancel(true);
        }
    }
}
