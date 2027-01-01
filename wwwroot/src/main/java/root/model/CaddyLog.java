package root.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record CaddyLog(
        String level,
        Instant ts,
        String logger,
        String msg,
        Request request,
        long bytesRead,
        String userId,
        double duration,
        long size,
        int status,
        Map<String, List<String>> respHeaders
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Request(
            String remoteIp,
            String remotePort,
            String clientIp,
            String proto,
            String method,
            String host,
            String uri,
            Map<String, List<String>> headers,
            Tls tls
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
    public record Tls(
            boolean resumed,
            int version,
            int cipherSuite,
            String proto,
            String serverName
    ) {
    }
}
