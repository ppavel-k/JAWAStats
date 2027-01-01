package root.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import root.configuration.AppProperties;
import root.model.CaddyLog;
import root.model.Statistics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class ParseService {

    private final ObjectMapper mapper;
    private final AggregateService aggregateService;
    private final AppProperties properties;

    public Statistics doParse(Path logPath) throws IOException {
        AggregateService.Builder builder = aggregateService.builder();
        try (Stream<String> lines = Files.lines(logPath)) {
            lines.limit(properties.maxLines()).forEach(line -> {
                try {
                    builder.accept(mapper.readValue(line, CaddyLog.class));
                } catch (Exception e) {
                    builder.recordMalformed();
                    log.debug("Skipping malformed log line: {}", e.getMessage());
                }
            });
        }
        return builder.build();
    }
}
