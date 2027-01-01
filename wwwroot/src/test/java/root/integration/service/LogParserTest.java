package root.integration.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import root.configuration.AppProperties;
import root.model.Statistics;
import root.model.aggregation.DayOfYear;
import root.model.aggregation.DayOfYearBot;
import root.model.aggregation.DayOfYearCode;
import root.model.aggregation.DayOfYearHost;
import root.model.aggregation.DayOfYearPage;
import root.model.aggregation.DayOfYearReferer;
import root.model.aggregation.MonthOfYear;
import root.service.AggregateService;
import root.service.ParseService;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogParserTest {

    @Test
    void parseLog() throws IOException, URISyntaxException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());

        AppProperties properties = new AppProperties(Path.of("caddy.log"), 10_000, "Europe/Paris",
                new AppProperties.Auth("admin", "admin"));
        ParseService parseService = new ParseService(mapper, new AggregateService(properties), properties);

        URL resource = getClass().getClassLoader().getResource("caddy.log");
        Statistics stats = parseService.doParse(Path.of(resource.toURI()));

        assertEquals(6, stats.dayHits().get(new DayOfYear(2025, 335)));
        assertEquals(24, stats.monthHits().get(new MonthOfYear(2025, 10)));
        assertEquals(6, stats.allHostHits().get(new DayOfYearHost(2025, 335, "44.255.130.211")));
        assertEquals(16, stats.botHits().get(new DayOfYearBot(2025, 305, "gptbot(at)openai.com")));
        assertEquals(51, stats.codeHits().entrySet().stream()
                .filter(e -> e.getKey().code() == 404).mapToInt(java.util.Map.Entry::getValue).sum());
        // Fixture has only internal referers, which are excluded by design.
        assertTrue(stats.refererHits().isEmpty());
        assertEquals(2, stats.assetHits().get(new DayOfYearPage(2025, 288, "/0")));
        assertTrue(!stats.pageHits().isEmpty());
        assertTrue(stats.lastProcessed() != null);
    }
}
