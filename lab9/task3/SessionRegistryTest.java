package lab9.task3;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class SessionRegistryTest {
    @RepeatedTest(10)
    void sameUserGetsExactlyOneSession() throws Exception {
        SessionRegistry registry = new SessionRegistry();
        List<Session> result = new RegistryExperiment().openConcurrently(registry, "Анна", 100);
        assertEquals(1, registry.snapshot().size());
        result.forEach(session -> assertSame(result.getFirst(), session));
    }

    @Test
    void staleTokenCannotCloseReopenedSession() {
        SessionRegistry registry = new SessionRegistry();
        Session old = registry.open("Анна");
        assertFalse(registry.close("Анна", UUID.randomUUID()));
        assertTrue(registry.close("Анна", old.token()));
        Session current = registry.open("Анна");
        assertNotEquals(old.token(), current.token());
        assertFalse(registry.close("Анна", old.token()));
        assertEquals(current, registry.find("Анна").orElseThrow());
    }

    @Test
    void snapshotsDoNotExposeRegistry() {
        SessionRegistry registry = new SessionRegistry();
        registry.open("Анна");
        Map<String, Session> snapshot = registry.snapshot();
        registry.open("Иван");
        assertEquals(1, snapshot.size());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertThrows(IllegalArgumentException.class, () -> registry.open(" "));
    }
}
