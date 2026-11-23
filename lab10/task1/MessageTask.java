package lab10.task1;

public final class MessageTask implements Runnable {
    @Override
    public void run() {
        System.out.println("Runnable выполнен в " + Thread.currentThread().getName());
    }
}
