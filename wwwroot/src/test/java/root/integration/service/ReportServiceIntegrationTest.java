package root.integration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import root.configuration.AppProperties;
import root.service.AggregateService;
import root.service.ParseService;
import root.service.ReportService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportServiceIntegrationTest {

    @TempDir
    Path tempDir;

    private ReportService reportService(Path logPath) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        AppProperties properties = new AppProperties(logPath, 10_000, "Europe/Paris",
                new AppProperties.Auth("admin", "admin"));
        return new ReportService(new ParseService(mapper, new AggregateService(properties), properties), properties);
    }

    private Path copyFixture() throws IOException {
        Path copy = tempDir.resolve("caddy.log");
        Files.copy(Path.of("src/test/resources/caddy.log"), copy, StandardCopyOption.REPLACE_EXISTING);
        return copy;
    }

    @Test
    void overviewBuiltFromRealFixture() throws IOException {
        var overview = reportService(copyFixture()).getOverview(2025);
        assertEquals(List.of("vse.abamo.eu"), overview.hosts());
        assertEquals(List.of(2025, 2026), overview.availableYears());
        assertEquals(24, overview.monthlyRows().get(10).totalHits()); // November 2025
        assertEquals(12, overview.months().size());
        assertTrue(!overview.lastProcessed().equals("\u2014"));
        // Fixture referers are all internal, so no referer entries are expected.
        assertTrue(overview.referers().stream().allMatch(r -> r.entries().isEmpty()));
    }

    @Test
    void overviewFor2026CountsJanuaryHits() throws IOException {
        var overview = reportService(copyFixture()).getOverview(2026);
        assertEquals(5, overview.monthlyRows().getFirst().totalHits());
    }

    @Test
    void appendingToLogInvalidatesCache() throws IOException {
        Path log = copyFixture();
        ReportService service = reportService(log);
        long before = service.getOverview(2025).monthlyRows().get(9).totalHits(); // October
        String firstLine = Files.readAllLines(log).getFirst();
        Files.writeString(log, "\n" + firstLine + "\n", java.nio.charset.StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.APPEND);
        Files.setLastModifiedTime(log, FileTime.fromMillis(System.currentTimeMillis() + 60_000));
        assertEquals(before + 1, service.getOverview(2025).monthlyRows().get(9).totalHits());
    }
}
