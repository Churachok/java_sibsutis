package lab10.task6;

import java.time.Duration;
import java.util.concurrent.TimeoutException;

public final class Deadline {
    private final long started;
    private final long budgetNanos;

    public Deadline(Duration budget) {
        budgetNanos = budget.toNanos();
        if (budgetNanos <= 0) { throw new IllegalArgumentException("Бюджет должен быть положительным"); }
        started = System.nanoTime();
    }

    public long remainingNanos() throws TimeoutException {
        long remaining = budgetNanos - (System.nanoTime() - started);
        if (remaining <= 0) { throw new TimeoutException("Общий временной бюджет исчерпан"); }
        return remaining;
    }
}
