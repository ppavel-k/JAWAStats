package root.configuration;

import gg.jte.CodeResolver;
import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JTE engine. In dev mode templates are loaded from disk for hot-reload;
 * otherwise precompiled templates are used. The ObjectMapper bean is left to
 * Spring Boot auto-configuration (Jackson + JavaTimeModule).
 */
@Configuration
public class ContextConfiguration {

    @Bean
    public TemplateEngine templateEngine(@Value("${gg.jte.developmentMode:false}") boolean devMode) {
        if (devMode) {
            Path templateDir = Files.exists(Path.of("src/main/jte"))
                    ? Path.of("src/main/jte")
                    : Path.of("wwwroot/src/main/jte");
            CodeResolver codeResolver = new DirectoryCodeResolver(templateDir);
            return TemplateEngine.create(codeResolver, Path.of("jte-classes"), ContentType.Html);
        }
        return TemplateEngine.createPrecompiled(ContentType.Html);
    }
}
