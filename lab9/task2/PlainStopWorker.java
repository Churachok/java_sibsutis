package lab9.task2;

public final class PlainStopWorker extends StopWorker {
    private boolean stop;

    @Override
    protected boolean stopRequested() {
        return stop;
    }

    @Override
    public void requestStop() {
        stop = true;
    }
}
