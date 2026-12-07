package lab9.task5;

import java.util.Objects;

public final class RacyInventory {
    private final Runnable afterRead;
    private int remaining;

    public RacyInventory(int remaining, Runnable afterRead) {
        if (remaining < 0) {
            throw new IllegalArgumentException("Количество мест не может быть отрицательным");
        }
        this.remaining = remaining;
        this.afterRead = Objects.requireNonNull(afterRead);
    }

    public boolean reserve() {
        int available = remaining;
        afterRead.run();
        if (available == 0) {
            return false;
        }
        remaining = available - 1;
        return true;
    }

    public int remaining() {
        return remaining;
    }
}
