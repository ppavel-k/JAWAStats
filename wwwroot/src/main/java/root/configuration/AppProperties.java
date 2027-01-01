package root.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties("app")
public record AppProperties(
        Path logPath,
        int maxLines,
        String zoneId,
        Auth auth
) {
    public record Auth(String username, String password) {
    }
}
