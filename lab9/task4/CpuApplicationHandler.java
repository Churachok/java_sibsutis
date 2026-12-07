package lab9.task4;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class CpuApplicationHandler implements ApplicationHandler {
    private final ConcurrentHashMap<Integer, Integer> processed = new ConcurrentHashMap<>();

    @Override
    public void handle(Application application) throws InterruptedException {
        int checksum = application.student().hashCode() ^ application.courseCode().hashCode();
        for (int i = 0; i < 10000; i++) {
            if ((i & 1023) == 0 && Thread.currentThread().isInterrupted()) {
                throw new InterruptedException("Обработка прервана");
            }
            checksum = Integer.rotateLeft(checksum ^ i, 5) * 31 + application.id();
        }
        if (processed.putIfAbsent(application.id(), checksum) != null) {
            throw new IllegalStateException("Заявка обработана повторно: " + application.id());
        }
    }

    public Map<Integer, Integer> snapshot() {
        return Map.copyOf(processed);
    }
}
