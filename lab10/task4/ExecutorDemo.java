package lab10.task4;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public final class ExecutorDemo {
    public void run() throws IOException, InterruptedException, ExecutionException, TimeoutException {
        starvation();
        Path file = Files.createTempFile("lab10-task4-", ".txt");
        try {
            Files.writeString(file, "Java, 64 часа\nSQL, 32 часа\nStreams, 24 часа\n");
            int processors = Runtime.getRuntime().availableProcessors();
            System.out.println("Раздельные пулы: CPU=" + processors + ", blocking I/O=4");
            try (ExecutorService cpu = Executors.newFixedThreadPool(processors, Thread.ofPlatform().name("cpu-", 0).factory());
                 ExecutorService io = Executors.newFixedThreadPool(4, Thread.ofPlatform().name("io-", 0).factory())) {
                workload(cpu, io, file);
            }
            System.out.println("Те же операции с virtual-thread-per-task для I/O:");
            try (ExecutorService cpu = Executors.newFixedThreadPool(processors, Thread.ofPlatform().name("cpu-", 0).factory());
                 ExecutorService io = Executors.newVirtualThreadPerTaskExecutor()) {
                workload(cpu, io, file);
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private void starvation() throws InterruptedException, ExecutionException {
        CountDownLatch parentsStarted = new CountDownLatch(2);
        CountDownLatch waitingForChildren = new CountDownLatch(2);
        List<Future<String>> parents = new ArrayList<>();
        try (ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(2)) {
            try {
                for (int i = 0; i < 2; i++) {
                    parents.add(executor.submit(new DependentTask(executor, parentsStarted, waitingForChildren)));
                }
                if (!waitingForChildren.await(2, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Родительские задачи не начали ожидание");
                }
                try {
                    parents.getFirst().get(100, TimeUnit.MILLISECONDS);
                    throw new AssertionError("Starvation не воспроизведён");
                } catch (TimeoutException e) {
                    System.out.println("Starvation: занято потоков=" + executor.getActiveCount() + ", дочерних задач в очереди=" + executor.getQueue().size());
                    System.out.println("Оба родителя ждут дочерние задачи из того же пула; свободных потоков для дочерних задач нет.");
                }
            } finally {
                parents.forEach(task -> task.cancel(true));
                executor.shutdownNow();
            }
        }
        System.out.println("Зависшие задачи отменены, неудачный пул завершён.");
    }

    private void workload(ExecutorService cpu, ExecutorService io, Path file)
            throws InterruptedException, ExecutionException, TimeoutException {
        List<Future<Long>> calculations = new ArrayList<>();
        List<Future<String>> reads = new ArrayList<>();
        try {
            for (int i = 0; i < 4; i++) {
                calculations.add(cpu.submit(new PrimeTask(100000 + i * 1000)));
                reads.add(io.submit(new CourseReadTask(file)));
            }
            for (Future<Long> result : calculations) { System.out.println("Сумма простых: " + result.get(2, TimeUnit.SECONDS)); }
            for (Future<String> result : reads) { System.out.println("Курсы: " + result.get(2, TimeUnit.SECONDS)); }
        } finally {
            calculations.forEach(task -> task.cancel(true));
            reads.forEach(task -> task.cancel(true));
        }
    }
}
