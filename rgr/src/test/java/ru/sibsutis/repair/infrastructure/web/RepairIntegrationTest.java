package ru.sibsutis.repair.infrastructure.web;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        args = "--spring.config.additional-location=classpath:/sla-override.yml")
class RepairIntegrationTest {
    @TempDir
    static Path reportDirectory;

    @LocalServerPort
    private int port;

    private final JsonMapper jsonMapper = new JsonMapper();

    @DynamicPropertySource
    static void reportDirectory(DynamicPropertyRegistry registry) {
        registry.add("repair.report.directory", () -> reportDirectory.toString());
    }

    @Test
    void createsAndReadsTicketOverHttp() throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> created = createTicket(client, "NORMAL");
            String location = created.headers().firstValue("Location").orElseThrow();
            HttpResponse<String> found = client.send(request(location).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            assertThat(found.statusCode()).isEqualTo(200);
            assertThat(jsonMapper.readTree(found.body())).isEqualTo(jsonMapper.readTree(created.body()));
        }
    }

    @Test
    void appliesYamlOverrideToUrgentTicketsOnly() throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            assertThat(repairTime(createTicket(client, "URGENT"))).isEqualTo(Duration.ofHours(4));
            assertThat(repairTime(createTicket(client, "NORMAL"))).isEqualTo(Duration.ofHours(48));
        }
    }

    @Test
    void exportsTheWorkloadToTheConfiguredDirectory() throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> workload = client.send(request("/reports/workload").GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> export = client.send(request("/reports/workload/csv")
                    .POST(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());

            assertThat(workload.statusCode()).isEqualTo(200);
            JsonNode report = jsonMapper.readTree(workload.body());
            JsonNode counts = report.get("byStatus");
            assertThat(report.get("overdueCount").asLong()).isEqualTo(1);
            assertThat(counts.get("ISSUED").asLong()).isZero();
            assertThat(export.statusCode()).isEqualTo(200);
            assertThat(export.headers().firstValue("Content-Type")).hasValue("text/csv;charset=UTF-8");
            assertThat(export.body()).isEqualTo("RECEIVED,IN_PROGRESS,READY,ISSUED,overdueCount\n"
                    + counts.get("RECEIVED") + "," + counts.get("IN_PROGRESS") + "," + counts.get("READY")
                    + ",0,1\n");
            assertThat(Files.readString(reportDirectory.resolve("workload.csv"))).isEqualTo(export.body());
        }
    }

    private HttpResponse<String> createTicket(HttpClient client, String priority) throws Exception {
        String body = """
                {"deviceName":"Camera","issueDescription":"Will not turn on","priority":"%s"}
                """.formatted(priority);
        HttpResponse<String> response = client.send(request("/tickets").header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
        assertThat(response.statusCode()).isEqualTo(201);
        return response;
    }

    private Duration repairTime(HttpResponse<String> response) {
        JsonNode ticket = jsonMapper.readTree(response.body());
        Instant receivedAt = Instant.parse(ticket.get("receivedAt").asString());
        Instant dueAt = Instant.parse(ticket.get("dueAt").asString());
        return Duration.between(receivedAt, dueAt);
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).timeout(Duration.ofSeconds(5));
    }
}
