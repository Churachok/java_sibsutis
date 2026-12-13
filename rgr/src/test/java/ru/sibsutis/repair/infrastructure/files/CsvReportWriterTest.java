package ru.sibsutis.repair.infrastructure.files;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import ru.sibsutis.repair.application.Workload;
import ru.sibsutis.repair.domain.TicketStatus;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

class CsvReportWriterTest {
    @TempDir
    Path directory;

    @Test
    void replacesTheReportWithNewCounts() throws Exception {
        CsvReportWriter writer = new CsvReportWriter(directory);
        writer.write(workload(1L));
        writer.write(workload(2L));

        assertThat(Files.readString(directory.resolve("workload.csv")))
                .isEqualTo("RECEIVED,IN_PROGRESS,READY,ISSUED,overdueCount\n2,0,0,0,0\n");
    }

    @Test
    void keepsPreviousReportWhenAtomicMoveIsUnsupported() throws Exception {
        CsvReportWriter writer = new CsvReportWriter(directory);
        Path report = directory.resolve("workload.csv");
        String previous = writer.write(workload(1L));

        try (MockedStatic<Files> files = mockStatic(Files.class, CALLS_REAL_METHODS)) {
            files.when(() -> Files.move(any(Path.class), eq(report), eq(ATOMIC_MOVE), eq(REPLACE_EXISTING)))
                    .thenThrow(new AtomicMoveNotSupportedException("temporary", "workload.csv", "Unsupported"));

            assertThatThrownBy(() -> writer.write(workload(2L)))
                    .isInstanceOf(AtomicMoveNotSupportedException.class);
        }

        assertThat(Files.readString(report)).isEqualTo(previous);
        try (Stream<Path> entries = Files.list(directory)) {
            assertThat(entries).containsExactly(report);
        }
    }

    private Workload workload(long received) {
        return new Workload(Map.of(TicketStatus.RECEIVED, received, TicketStatus.IN_PROGRESS, 0L,
                TicketStatus.READY, 0L, TicketStatus.ISSUED, 0L), 0L);
    }
}
