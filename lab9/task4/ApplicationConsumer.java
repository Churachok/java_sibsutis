package lab9.task4;

import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;

public final class ApplicationConsumer implements Callable<Integer> {
    private final BlockingQueue<QueueMessage> queue;
    private final ApplicationHandler handler;

    public ApplicationConsumer(BlockingQueue<QueueMessage> queue, ApplicationHandler handler) {
        this.queue = Objects.requireNonNull(queue);
        this.handler = Objects.requireNonNull(handler);
    }

    @Override
    public Integer call() throws InterruptedException {
        int processed = 0;
        while (true) {
            QueueMessage message = queue.take();
            if (message == StopSignal.INSTANCE) {
                return processed;
            }
            handler.handle((Application) message);
            processed++;
        }
    }
}
