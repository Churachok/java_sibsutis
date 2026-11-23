package lab10.task6;

import java.util.concurrent.Callable;

public final class CardTask implements Callable<String> {
    private final Course course;
    private final int enrollmentCount;
    private final long templateDelayMillis;

    public CardTask(Course course, int enrollmentCount, long templateDelayMillis) {
        this.course = course;
        this.enrollmentCount = enrollmentCount;
        this.templateDelayMillis = templateDelayMillis;
    }

    @Override
    public String call() throws InterruptedException {
        try {
            Thread.sleep(templateDelayMillis);
            return course.title() + ", записей: " + enrollmentCount;
        } finally {
            System.out.println("Сборка карточки завершила тело задачи.");
        }
    }
}
