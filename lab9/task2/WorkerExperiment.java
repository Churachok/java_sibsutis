package lab9.task2;

import java.util.concurrent.TimeUnit;

public final class WorkerExperiment {
    public WorkerResult run(StopWorker worker) throws InterruptedException {
        Thread thread = Thread.ofPlatform().daemon(true)
            .name("stop-" + worker.getClass().getSimpleName()).unstarted(worker);
        thread.start();
        boolean stoppedByFlag;
        try {
            if (!worker.awaitStart()) {
                throw new IllegalStateException("Worker не запустился");
            }
            worker.requestStop();
            thread.join(500);
            stoppedByFlag = !thread.isAlive();
        } finally {
            thread.interrupt();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(2);
            boolean interrupted = Thread.interrupted();
            while (thread.isAlive() && System.nanoTime() < deadline) {
                try {
                    TimeUnit.NANOSECONDS.timedJoin(thread, Math.max(1, deadline - System.nanoTime()));
                } catch (InterruptedException e) {
                    interrupted = true;
                }
            }
            if (interrupted) {
                Thread.currentThread().interrupt();
            }
            if (thread.isAlive()) {
                throw new IllegalStateException("Worker не остановился после interrupt");
            }
        }
        return new WorkerResult(worker.getClass().getSimpleName(), stoppedByFlag, worker.operations());
    }
}
