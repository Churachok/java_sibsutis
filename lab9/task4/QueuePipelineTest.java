package lab9.task4;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class QueuePipelineTest {
    @ParameterizedTest
    @EnumSource(BackendType.class)
    void everyApplicationIsProcessedExactlyOnce(BackendType type) throws Exception {
        Set<Integer> processed = ConcurrentHashMap.newKeySet();
        PipelineReport report = new QueuePipeline(type).run(batches(), 3, 2, Duration.ofSeconds(3), application -> {
            if (!processed.add(application.id())) {
                throw new IllegalStateException("Повтор заявки");
            }
        });
        assertEquals(200, report.produced());
        assertEquals(200, report.processed());
        assertEquals(200, processed.size());
        assertEquals(5, report.workers().size());
        assertNoWorkers();
    }

    @ParameterizedTest
    @EnumSource(BackendType.class)
    void consumerFailureCancelsBlockedProducers(BackendType type) {
        ExecutionException error = assertThrows(ExecutionException.class,
            () -> new QueuePipeline(type).run(batches(), 1, 1, Duration.ofSeconds(3), application -> {
                throw new IllegalStateException("Обработчик сломан");
            }));
        assertInstanceOf(IllegalStateException.class, error.getCause());
        assertNoWorkers();
    }

    @ParameterizedTest
    @EnumSource(BackendType.class)
    void timeoutInterruptsWaitingConsumersAndProducers(BackendType type) {
        CountDownLatch neverReleased = new CountDownLatch(1);
        assertThrows(TimeoutException.class,
            () -> new QueuePipeline(type).run(batches(), 1, 1, Duration.ofMillis(150),
                application -> neverReleased.await()));
        assertNoWorkers();
    }

    @ParameterizedTest
    @EnumSource(BackendType.class)
    void emptyBatchesStillStopEveryConsumer(BackendType type) throws Exception {
        PipelineReport report = new QueuePipeline(type)
            .run(List.of(List.of(), List.of()), 3, 1, Duration.ofSeconds(3), application -> {});
        assertEquals(0, report.produced());
        assertEquals(0, report.processed());
        assertNoWorkers();
    }

    @Test
    void fullQueuePreventsProducerFromCompletingUntilSpaceIsAvailable() throws Exception {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(1);
        queue.put(1);
        CountDownLatch started = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<?> producer = null;
        try {
            producer = executor.submit(() -> {
                started.countDown();
                queue.put(2);
                return null;
            });
            assertTrue(started.await(2, TimeUnit.SECONDS));
            assertFalse(producer.isDone());
            assertEquals(1, queue.take());
            producer.get(2, TimeUnit.SECONDS);
            assertEquals(2, queue.take());
        } finally {
            if (producer != null) {
                producer.cancel(true);
            }
            executor.shutdownNow();
            assertTrue(executor.awaitTermination(2, TimeUnit.SECONDS));
        }
    }

    @Test
    void executorFallsBackToShutdownNowForUnfinishedTask() throws Exception {
        ExecutorBackend backend = new ExecutorBackend(1);
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        try (backend) {
            backend.execute(() -> {
                started.countDown();
                try {
                    new CountDownLatch(1).await();
                } catch (InterruptedException e) {
                    interrupted.countDown();
                    Thread.currentThread().interrupt();
                }
            });
            assertTrue(started.await(2, TimeUnit.SECONDS));
        }
        assertEquals(0, interrupted.getCount());
        assertNoWorkers();
    }

    private List<List<Application>> batches() {
        return List.of(batch(1), batch(101));
    }

    private List<Application> batch(int first) {
        return IntStream.range(first, first + 100)
            .mapToObj(id -> new Application(id, "S" + id, "JAVA-101")).toList();
    }

    private void assertNoWorkers() {
        assertTrue(Thread.getAllStackTraces().keySet().stream()
            .noneMatch(thread -> thread.isAlive() && thread.getName().startsWith("task4-")));
    }
}
