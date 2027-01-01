package root.e2e.support;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Base for browser e2e tests: starts the real app on a random port and drives
 * it with Playwright. Tests are skipped (not failed) when no Playwright
 * browser is installed, so {@code ./mvnw test} stays green on machines
 * without a browser; install one with {@code npx playwright@1.49.0 install chromium}.
 * Screenshots land in {@code target/e2e-screenshots/} (override with
 * {@code -Djawastats.e2e.screenshots=<dir>}).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class AbstractE2ETest {

    @LocalServerPort
    private int port;

    protected Playwright playwright;
    protected Browser browser;

    @BeforeEach
    void setUpBrowser() {
        try {
            playwright = Playwright.create();
            browser = playwright.chromium().launch(
                    new com.microsoft.playwright.BrowserType.LaunchOptions().setHeadless(true));
        } catch (Exception e) {
            Assumptions.assumeTrue(false, "Playwright browser unavailable: " + e.getMessage());
        }
    }

    @AfterEach
    void tearDownBrowser() {
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    protected String baseUrl() {
        return "http://localhost:" + port;
    }

    protected Page newPage() {
        BrowserContext context = browser.newContext(
                new Browser.NewContextOptions().setViewportSize(1280, 900));
        return context.newPage();
    }

    protected void screenshot(Page page, String name) throws Exception {
        Path dir = Path.of(System.getProperty("jawastats.e2e.screenshots", "target/e2e-screenshots"));
        Files.createDirectories(dir);
        page.screenshot(new Page.ScreenshotOptions().setPath(dir.resolve(name)));
    }

    /** Logs in with the default credentials from application.properties (admin/admin). */
    protected void login(Page page) {
        page.navigate(baseUrl() + "/login");
        page.locator("input[name='username']").fill("admin");
        page.locator("input[name='password']").fill("admin");
        page.locator("button[type='submit']").click();
        page.waitForURL("**/");
        page.waitForLoadState();
    }
}
