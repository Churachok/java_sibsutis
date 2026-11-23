package lab10.task6;

import java.io.IOException;
import java.util.concurrent.Callable;

public final class CourseLoadTask implements Callable<Course> {
    private final long delayMillis;
    private final boolean fail;

    public CourseLoadTask(long delayMillis, boolean fail) {
        this.delayMillis = delayMillis;
        this.fail = fail;
    }

    @Override
    public Course call() throws IOException, InterruptedException {
        try {
            Thread.sleep(delayMillis);
            if (fail) { throw new IOException("Учебная ошибка загрузки курса"); }
            return new Course(1, "Java");
        } finally {
            System.out.println("Загрузка курса завершила тело задачи.");
        }
    }
}
