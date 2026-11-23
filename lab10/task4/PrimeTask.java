package lab10.task4;

import java.util.concurrent.Callable;

public final class PrimeTask implements Callable<Long> {
    private final int limit;

    public PrimeTask(int limit) { this.limit = limit; }

    @Override
    public Long call() throws InterruptedException {
        long sum = 0;
        for (int number = 2; number <= limit; number++) {
            if (Thread.interrupted()) { throw new InterruptedException("Вычисление прервано"); }
            boolean prime = true;
            for (int divisor = 2; divisor <= number / divisor; divisor++) {
                if (number % divisor == 0) { prime = false; break; }
            }
            if (prime) { sum += number; }
        }
        return sum;
    }
}
