package ru.sibsutis.repair.infrastructure.files;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import ru.sibsutis.repair.application.Workload;
import ru.sibsutis.repair.domain.TicketStatus;

public class CsvReportWriter {
    private final Path directory;

    public CsvReportWriter(Path directory) {
        this.directory = directory;
    }

    public String write(Workload workload) throws IOException {
        String csv = "RECEIVED,IN_PROGRESS,READY,ISSUED,overdueCount\n"
                + workload.byStatus().get(TicketStatus.RECEIVED) + ","
                + workload.byStatus().get(TicketStatus.IN_PROGRESS) + ","
                + workload.byStatus().get(TicketStatus.READY) + ","
                + workload.byStatus().get(TicketStatus.ISSUED) + ","
                + workload.overdueCount() + "\n";

        Files.createDirectories(directory);
        Path temporaryFile = Files.createTempFile(directory, "workload-", ".tmp");
        try {
            Files.writeString(temporaryFile, csv, StandardCharsets.UTF_8);
            Files.move(temporaryFile, directory.resolve("workload.csv"),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            try {
                Files.deleteIfExists(temporaryFile);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            throw exception;
        }
        return csv;
    }
}
