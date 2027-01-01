package root.unit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import root.configuration.AppProperties;
import root.model.Statistics;
import root.model.aggregation.DayOfYear;
import root.service.AggregateService;
import root.service.ParseService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParseServiceTest {

    @TempDir
    Path tempDir;

    private static final String VALID_LINE = "{\"level\":\"info\",\"ts\":1760523427.479548,\"logger\":\"http.log.access.log0\",\"msg\":\"handled request\",\"request\":{\"remote_ip\":\"185.63.99.74\",\"remote_port\":\"40012\",\"client_ip\":\"185.63.99.74\",\"proto\":\"HTTP/2.0\",\"method\":\"GET\",\"host\":\"vse.abamo.eu\",\"uri\":\"/0\",\"headers\":{},\"tls\":null},\"bytes_read\":0,\"user_id\":\"\",\"duration\":0.08,\"size\":603263,\"status\":200,\"resp_headers\":{}}";

    private ParseService service(int maxLines) {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        AppProperties properties = new AppProperties(Path.of("caddy.log"), maxLines, "Europe/Paris",
                new AppProperties.Auth("admin", "admin"));
        return new ParseService(mapper, new AggregateService(properties), properties);
    }

    private Path writeLog(String... lines) throws IOException {
        Path file = tempDir.resolve("test.log");
        Files.writeString(file, String.join("\n", lines));
        return file;
    }

    @Test
    void parsesValidLine() throws IOException {
        Statistics stats = service(10_000).doParse(writeLog(VALID_LINE));
        // 1760523427 = 2025-10-15 (day 288).
        assertEquals(1, stats.dayHits().get(new DayOfYear(2025, 288)));
        assertEquals(Instant.parse("2025-10-15T10:17:07.479548Z"), stats.lastProcessed());
        assertEquals(0, stats.malformedLines());
    }

    @Test
    void malformedLinesAreCountedAndSkipped() throws IOException {
        Statistics stats = service(10_000).doParse(writeLog("not json", VALID_LINE, "{broken"));
        assertEquals(2, stats.malformedLines());
        assertEquals(1, stats.dayHits().get(new DayOfYear(2025, 288)));
    }

    @Test
    void respectsMaxLines() throws IOException {
        Statistics stats = service(2).doParse(writeLog(VALID_LINE, VALID_LINE, VALID_LINE));
        assertEquals(2, stats.dayHits().get(new DayOfYear(2025, 288)));
    }

    @Test
    void emptyFileProducesEmptyStatistics() throws IOException {
        Statistics stats = service(10_000).doParse(writeLog());
        assertTrue(stats.dayHits().isEmpty());
        assertEquals(0, stats.malformedLines());
    }

    @Test
    void missingFileThrowsIOException() {
        assertThrows(IOException.class, () -> service(10_000).doParse(tempDir.resolve("missing.log")));
    }
}
