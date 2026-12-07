package lab9.task4;

import java.util.List;

public record PipelineReport(int produced, int processed, int queueCapacity, List<String> workers) {
    public PipelineReport {
        workers = List.copyOf(workers);
    }
}
