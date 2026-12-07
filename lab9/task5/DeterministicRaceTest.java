package lab9.task5;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(8)
class DeterministicRaceTest {
    @RepeatedTest(20)
    void oneSeatIsDeterministicallySoldTwice() throws Exception {
        RaceExperiment experiment = new RaceExperiment();
        try (experiment) {
            RaceOutcome outcome = experiment.run();
            assertEquals(2, outcome.successfulReservations());
            assertEquals(0, outcome.remaining());
        } finally {
            assertTrue(experiment.isTerminated());
        }
    }

    @Test
    void executorIsReleasedEvenWhenClientFails() {
        RaceExperiment experiment = new RaceExperiment();
        assertThrows(IllegalStateException.class, () -> {
            try (experiment) {
                experiment.run();
                throw new IllegalStateException("Ошибка вызывающего кода");
            }
        });
        assertTrue(experiment.isTerminated());
    }
}
