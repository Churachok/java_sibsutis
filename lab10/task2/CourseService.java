package lab10.task2;

import java.util.concurrent.*;

public final class CourseService {
    private final Executor executor;
    private final StageLogger logger;

    public CourseService(Executor executor, StageLogger logger) {
        this.executor = executor;
        this.logger = logger;
    }

    public CompletableFuture<Course> load(int id) {
        return CompletableFuture.supplyAsync(() -> {
            logger.print("supplyAsync: учебная загрузка курса");
            return new Course(id, "Java", 64);
        }, executor);
    }
}
