package lab10.task6;

import java.util.concurrent.Callable;

public final class EnrollmentCountTask implements Callable<Integer> {
    private final long delayMillis;

    public EnrollmentCountTask(long delayMillis) { this.delayMillis = delayMillis; }

    @Override
    public Integer call() throws InterruptedException {
        try {
            Thread.sleep(delayMillis);
            return 42;
        } finally {
            System.out.println("Загрузка числа записей завершила тело задачи.");
        }
    }
}
