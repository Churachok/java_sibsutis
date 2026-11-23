package lab10.task3;

import java.util.List;

public record BatchResult(List<Course> courses, List<CourseError> errors) {
    public BatchResult {
        courses = List.copyOf(courses);
        errors = List.copyOf(errors);
    }
}
