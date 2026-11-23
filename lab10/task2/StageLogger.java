package lab10.task2;

public final class StageLogger {
    public void print(String stage) {
        Thread thread = Thread.currentThread();
        System.out.println(stage + ": " + thread.getName() + ", virtual=" + thread.isVirtual());
    }
}
