package lab10.task3;

import java.util.*;
import java.util.concurrent.*;

public final class CourseBatch {
    private final ExecutorService executor;
    private final CourseLoader loader;

    public CourseBatch(ExecutorService executor, CourseLoader loader) {
        this.executor = executor;
        this.loader = loader;
    }

    public CompletableFuture<List<Course>> failFast(List<Integer> ids) {
        List<CourseRequest> requests = submit(ids);
        CompletableFuture<List<Course>> result = new CompletableFuture<>();
        CompletableFuture.allOf(requests.stream().map(CourseRequest::result).toArray(CompletableFuture<?>[]::new))
            .thenApply(ignored -> requests.stream().map(request -> request.result().join()).toList())
            .whenComplete((courses, error) -> {
                if (error == null) { result.complete(courses); }
            });
        result.whenComplete((courses, error) -> {
            if (error != null) { requests.forEach(CourseRequest::cancel); }
        });
        for (CourseRequest request : requests) {
            request.result().whenComplete((course, error) -> {
                if (error != null) { result.completeExceptionally(error); }
            });
        }
        return result;
    }

    public CompletableFuture<BatchResult> partial(List<Integer> ids) {
        List<CourseRequest> requests = submit(ids);
        List<CompletableFuture<CourseOutcome>> outcomes = new ArrayList<>();
        for (int index = 0; index < requests.size(); index++) {
            int position = index;
            int id = ids.get(index);
            outcomes.add(requests.get(index).result().handle((course, error) -> error == null
                ? new CourseOutcome(course, null)
                : new CourseOutcome(null, new CourseError(position, id, error.getClass().getSimpleName(), error.getMessage()))));
        }
        CompletableFuture<BatchResult> result = CompletableFuture.allOf(outcomes.toArray(CompletableFuture<?>[]::new))
            .thenApply(ignored -> {
                List<CourseOutcome> completed = outcomes.stream().map(CompletableFuture::join).toList();
                return new BatchResult(completed.stream().filter(outcome -> outcome.error() == null).map(CourseOutcome::course).toList(),
                    completed.stream().filter(outcome -> outcome.error() != null).map(CourseOutcome::error).toList());
            });
        result.whenComplete((report, error) -> {
            if (result.isCancelled()) { requests.forEach(CourseRequest::cancel); }
        });
        return result;
    }

    private List<CourseRequest> submit(List<Integer> ids) {
        List<CourseRequest> requests = new ArrayList<>();
        try {
            for (int id : ids) { requests.add(new CourseRequest(id, loader, executor)); }
            return requests;
        } catch (RuntimeException e) {
            requests.forEach(CourseRequest::cancel);
            throw e;
        }
    }
}
