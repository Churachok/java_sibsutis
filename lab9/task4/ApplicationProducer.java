package lab9.task4;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;

public final class ApplicationProducer implements Callable<Integer> {
    private final BlockingQueue<QueueMessage> queue;
    private final List<Application> applications;

    public ApplicationProducer(BlockingQueue<QueueMessage> queue, List<Application> applications) {
        this.queue = Objects.requireNonNull(queue);
        this.applications = List.copyOf(applications);
    }

    @Override
    public Integer call() throws InterruptedException {
        for (Application application : applications) {
            queue.put(application);
        }
        return applications.size();
    }
}
