package lab10.task3;

import java.util.concurrent.*;

public final class CourseRequest {
    private final CompletableFuture<Course> result = new CompletableFuture<>();
    private final Future<?> task;

    public CourseRequest(int id, CourseLoader loader, ExecutorService executor) {
        task = executor.submit(() -> {
            try {
                result.complete(loader.load(id));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                result.completeExceptionally(e);
            } catch (Throwable e) {
                result.completeExceptionally(e);
            }
        });
    }

    public CompletableFuture<Course> result() { return result; }

    public void cancel() {
        task.cancel(true);
        result.cancel(false);
    }
}
