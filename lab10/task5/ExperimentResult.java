package lab10.task5;

import java.util.Locale;

public record ExperimentResult(String mode, int completed, double wallMillis, double cpuMillis, int activePeak, ResourceUsage resources) {
    public void print() {
        System.out.printf(Locale.ROOT, "%s: Java=%s, доступных CPU=%d, задач=%d%n", mode,
            System.getProperty("java.version"), Runtime.getRuntime().availableProcessors(), completed);
        System.out.printf(Locale.ROOT, "Время=%.1f мс, CPU процесса=%.1f мс (-1: недоступно), пик platform threads=%d, пик активных задач=%d%n",
            wallMillis, cpuMillis, resources.platformThreads(), activePeak);
        System.out.printf(Locale.ROOT, "Heap до/пик=%.1f/%.1f MiB, RSS до/пик=%.1f/%.1f MiB (-1: недоступно)%n",
            mib(resources.heapBaseline()), mib(resources.heapPeak()), mib(resources.rssBaseline()), mib(resources.rssPeak()));
    }

    private double mib(long bytes) { return bytes < 0 ? -1 : bytes / 1048576.0; }
}
