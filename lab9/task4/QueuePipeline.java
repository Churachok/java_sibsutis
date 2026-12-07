package lab9.task4;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class QueuePipeline {
    private final BackendType type;

    public QueuePipeline(BackendType type) {
        this.type = Objects.requireNonNull(type);
    }

    public PipelineReport run(List<List<Application>> batches, int consumers, int capacity,
                              Duration timeout, ApplicationHandler handler)
        throws InterruptedException, ExecutionException, TimeoutException {
        if (batches.isEmpty() || consumers < 1 || capacity < 1 || timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("Нужны producers, consumers, положительная ёмкость и timeout");
        }
        Objects.requireNonNull(handler);
        List<List<Application>> input = batches.stream().map(List::copyOf).toList();
        BlockingQueue<QueueMessage> queue = new ArrayBlockingQueue<>(capacity);
        BlockingQueue<Future<StageResult>> completed = new LinkedBlockingQueue<>();
        List<Future<StageResult>> tasks = new ArrayList<>();
        long deadline = System.nanoTime() + timeout.toNanos();
        try (ProcessingBackend backend = createBackend(input.size() + consumers)) {
            try {
                for (int i = 0; i < consumers; i++) {
                    ApplicationConsumer consumer = new ApplicationConsumer(queue, handler);
                    submit(() -> new StageResult(false, consumer.call()), backend, completed, tasks);
                }
                for (List<Application> batch : input) {
                    ApplicationProducer producer = new ApplicationProducer(queue, batch);
                    submit(() -> new StageResult(true, producer.call()), backend, completed, tasks);
                }
                int producersDone = 0;
                int produced = 0;
                int processed = 0;
                for (int done = 0; done < tasks.size(); done++) {
                    Future<StageResult> task = completed.poll(remaining(deadline), TimeUnit.NANOSECONDS);
                    if (task == null) {
                        throw new TimeoutException("Истекло время обработки заявок");
                    }
                    StageResult result = task.get();
                    if (result.producer()) {
                        produced += result.count();
                        producersDone++;
                        if (producersDone == input.size()) {
                            for (int i = 0; i < consumers; i++) {
                                if (!queue.offer(StopSignal.INSTANCE, remaining(deadline), TimeUnit.NANOSECONDS)) {
                                    throw new TimeoutException("Не удалось отправить сигнал завершения");
                                }
                            }
                        }
                    } else {
                        processed += result.count();
                    }
                }
                return new PipelineReport(produced, processed, capacity, backend.workerNames());
            } finally {
                tasks.forEach(task -> task.cancel(true));
            }
        }
    }

    private ProcessingBackend createBackend(int workers) {
        return switch (type) {
            case THREADS -> new ThreadBackend();
            case EXECUTOR -> new ExecutorBackend(workers);
        };
    }

    private void submit(Callable<StageResult> operation, ProcessingBackend backend,
                        BlockingQueue<Future<StageResult>> completed, List<Future<StageResult>> tasks) {
        FutureTask<StageResult> task = new FutureTask<>(operation) {
            @Override
            protected void done() {
                completed.add(this);
            }
        };
        tasks.add(task);
        backend.execute(task);
    }

    private long remaining(long deadline) throws TimeoutException {
        long nanos = deadline - System.nanoTime();
        if (nanos <= 0) {
            throw new TimeoutException("Истекло время обработки заявок");
        }
        return nanos;
    }

    private record StageResult(boolean producer, int count) {}
}
