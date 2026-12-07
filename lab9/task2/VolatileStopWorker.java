package lab9.task2;

public final class VolatileStopWorker extends StopWorker {
    private volatile boolean stop;

    @Override
    protected boolean stopRequested() {
        return stop;
    }

    @Override
    public void requestStop() {
        stop = true;
    }
}
