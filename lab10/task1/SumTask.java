package lab10.task1;

import java.io.IOException;
import java.util.concurrent.*;

public final class SumTask implements Callable<Long> {
    private final int limit;

    public SumTask(int limit) { this.limit = limit; }

    @Override
    public Long call() throws IOException, InterruptedException, TimeoutException {
        if (limit < 0) { throw new IOException("Отрицательная граница суммы"); }
        if (limit == 0) { throw new TimeoutException("Учебная ошибка timeout внутри вычисления"); }
        long sum = 0;
        for (long value = 1; value <= limit; value++) {
            if (Thread.interrupted()) { throw new InterruptedException("Подсчёт прерван"); }
            sum += value;
        }
        return sum;
    }
}
