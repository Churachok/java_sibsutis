package ru.sibsutis.repair.infrastructure.web;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.sibsutis.repair.application.Workload;
import ru.sibsutis.repair.application.WorkloadService;
import ru.sibsutis.repair.infrastructure.files.CsvReportWriter;

@RestController
@RequestMapping("/reports/workload")
public class ReportController {
    private final WorkloadService service;
    private final CsvReportWriter writer;

    public ReportController(WorkloadService service, CsvReportWriter writer) {
        this.service = service;
        this.writer = writer;
    }

    @GetMapping
    public Workload getWorkload() {
        return service.getWorkload();
    }

    @PostMapping(value = "/csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<String> exportWorkload() throws IOException {
        String csv = writer.write(service.getWorkload());
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=workload.csv")
                .body(csv);
    }
}
