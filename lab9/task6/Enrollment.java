package lab9.task6;

public record Enrollment(String student) {
    public Enrollment {
        CourseEnrollment.requireStudent(student);
    }
}
