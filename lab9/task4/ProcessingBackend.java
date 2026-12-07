package lab9.task4;

import java.util.List;

public interface ProcessingBackend extends AutoCloseable {
    void execute(Runnable task);
    List<String> workerNames();
    @Override
    void close();
}
