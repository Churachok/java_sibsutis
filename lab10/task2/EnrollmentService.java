package lab10.task2;

import java.util.List;
import java.util.concurrent.*;

public final class EnrollmentService {
    private final Executor executor;
    private final StageLogger logger;

    public EnrollmentService(Executor executor, StageLogger logger) {
        this.executor = executor;
        this.logger = logger;
    }

    public CompletableFuture<List<Enrollment>> load(User user) {
        return CompletableFuture.supplyAsync(() -> {
            logger.print("supplyAsync: учебная загрузка записей пользователя " + user.id());
            return List.of(new Enrollment(user.id(), 1), new Enrollment(user.id(), 2));
        }, executor);
    }
}
