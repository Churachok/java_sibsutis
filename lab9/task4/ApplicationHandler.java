package lab9.task4;

@FunctionalInterface
public interface ApplicationHandler {
    void handle(Application application) throws InterruptedException;
}
