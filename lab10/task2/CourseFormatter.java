package lab10.task2;

import java.util.function.Function;

public final class CourseFormatter implements Function<Course, String> {
    private final StageLogger logger;

    public CourseFormatter(StageLogger logger) { this.logger = logger; }

    @Override
    public String apply(Course course) {
        logger.print("thenApply: форматирование");
        return course.id() + ". " + course.title() + " — " + course.hours() + " часов";
    }
}
