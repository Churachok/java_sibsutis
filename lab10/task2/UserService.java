package lab10.task2;

import java.util.concurrent.*;

public final class UserService {
    private final Executor executor;
    private final StageLogger logger;

    public UserService(Executor executor, StageLogger logger) {
        this.executor = executor;
        this.logger = logger;
    }

    public CompletableFuture<User> load(int id) {
        return CompletableFuture.supplyAsync(() -> {
            logger.print("supplyAsync: учебная загрузка пользователя");
            return new User(id, "Анна");
        }, executor);
    }
}
