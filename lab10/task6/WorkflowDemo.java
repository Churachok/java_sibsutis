package lab10.task6;

import java.time.Duration;
import java.util.concurrent.*;

public final class WorkflowDemo {
    public void run(String name, Duration budget, long courseDelay, long enrollmentDelay, long cardDelay, boolean failCourse)
            throws InterruptedException {
        System.out.println(name + ", общий бюджет " + budget.toMillis() + " мс");
        long started = System.nanoTime();
        try {
            String card = new CourseWorkflow().loadCard(budget, courseDelay, enrollmentDelay, cardDelay, failCourse);
            System.out.println("Карточка: " + card);
        } catch (TimeoutException e) {
            System.out.println("Истёк общий deadline, оставшаяся работа отменена.");
        } catch (ExecutionException e) {
            System.out.println("Ошибка вычисления, оставшаяся работа отменена: " + e.getCause());
        }
        System.out.println("Время вместе с очисткой, мс: " + TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started));
    }
}
