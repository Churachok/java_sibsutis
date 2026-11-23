package lab10.task1;

import java.io.*;
import java.nio.file.*;
import java.util.concurrent.CountDownLatch;

public final class FileTask implements Runnable {
    private final Path file;
    private final CountDownLatch started;
    private final CountDownLatch finished;

    public FileTask(Path file, CountDownLatch started, CountDownLatch finished) {
        this.file = file;
        this.started = started;
        this.finished = finished;
    }

    @Override
    public void run() {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            started.countDown();
            String line;
            while ((line = reader.readLine()) != null) {
                Thread.sleep(1000);
                System.out.println("Прочитан курс: " + line);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Runnable обработал interruption, флаг: " + Thread.currentThread().isInterrupted());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } finally {
            System.out.println("Чтение завершено, файловый ресурс освобождён.");
            finished.countDown();
        }
    }
}
