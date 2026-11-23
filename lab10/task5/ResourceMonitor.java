package lab10.task5;

import java.io.IOException;
import java.lang.management.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

public final class ResourceMonitor implements AutoCloseable {
    private final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
    private final MemoryMXBean memory = ManagementFactory.getMemoryMXBean();
    private final long heapBaseline = memory.getHeapMemoryUsage().getUsed();
    private final long rssBaseline = rss();
    private final AtomicLong heapPeak = new AtomicLong(heapBaseline);
    private final AtomicLong rssPeak = new AtomicLong(rssBaseline);
    private final ScheduledExecutorService sampler = Executors.newSingleThreadScheduledExecutor(
        Thread.ofPlatform().daemon(true).name("resource-sampler").factory());

    public ResourceMonitor() {
        threads.resetPeakThreadCount();
        sampler.scheduleWithFixedDelay(this::sample, 0, 10, TimeUnit.MILLISECONDS);
    }

    public ResourceUsage snapshot() {
        sample();
        return new ResourceUsage(threads.getPeakThreadCount(), heapBaseline, heapPeak.get(), rssBaseline, rssPeak.get());
    }

    private void sample() {
        heapPeak.accumulateAndGet(memory.getHeapMemoryUsage().getUsed(), Math::max);
        rssPeak.accumulateAndGet(rss(), Math::max);
    }

    private long rss() {
        try {
            for (String line : Files.readAllLines(Path.of("/proc/self/status"))) {
                if (line.startsWith("VmRSS:")) { return Long.parseLong(line.trim().split("\\s+")[1]) * 1024; }
            }
        } catch (IOException | SecurityException | NumberFormatException e) {
            return -1;
        }
        return -1;
    }

    @Override
    public void close() {
        sampler.shutdownNow();
        sampler.close();
    }
}
