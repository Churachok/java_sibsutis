package lab9.task2;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(10)
class VisibilityTest {
    @Test
    void volatileWorkerStopsByFlag() throws InterruptedException {
        assertTrue(new WorkerExperiment().run(new VolatileStopWorker()).stoppedByFlag());
    }

    @Test
    void unsafeExperimentStillCleansUpItsWorker() throws InterruptedException {
        new WorkerExperiment().run(new PlainStopWorker());
        assertFalse(Thread.getAllStackTraces().keySet().stream()
            .anyMatch(thread -> thread.isAlive() && thread.getName().equals("stop-PlainStopWorker")));
    }

    @RepeatedTest(5)
    void volatileDoesNotMakeIncrementAtomic() throws Exception {
        assertEquals(100, new VolatileCounterExperiment().run());
    }
}
