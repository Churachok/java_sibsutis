package lab9.task1;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Timeout(10)
class CounterTest {
    @RepeatedTest(10)
    void controlledInterleavingLosesIncrements() throws Exception {
        BarrierStep step = new BarrierStep(4);
        Counter counter = new UnsafeCounter(step, step);
        assertEquals(100, new CounterExperiment().run(counter, 4, 100));
    }

    @ParameterizedTest
    @MethodSource("safeCounters")
    void synchronizationPreservesEveryIncrement(Counter counter) throws Exception {
        assertEquals(80000, new CounterExperiment().run(counter, 8, 10000));
    }

    static Stream<Counter> safeCounters() {
        return Stream.of(new SynchronizedMethodCounter(), new SynchronizedBlockCounter());
    }
}
