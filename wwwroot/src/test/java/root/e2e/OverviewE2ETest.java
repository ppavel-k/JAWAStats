package root.e2e;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.Test;
import root.e2e.support.AbstractE2ETest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OverviewE2ETest extends AbstractE2ETest {

    @Test
    void year2025ShowsFixtureDataAndScreenshot() throws Exception {
        Page page = newPage();
        login(page);
        page.navigate(baseUrl() + "/year/2025");
        page.waitForLoadState();
        assertTrue(page.content().contains("Weekly view"));
        assertTrue(page.content().contains("octobre"));
        assertTrue(page.content().contains("vse.abamo.eu"));
        screenshot(page, "overview-2025.png");
    }

    @Test
    void year2026ShowsJanuaryAndScreenshot() throws Exception {
        Page page = newPage();
        login(page);
        page.navigate(baseUrl() + "/year/2026");
        page.waitForLoadState();
        assertTrue(page.content().contains("janvier"));
        screenshot(page, "overview-2026.png");
    }

    @Test
    void invalidYearReturns400() throws Exception {
        Page page = newPage();
        login(page);
        Response response = page.navigate(baseUrl() + "/year/1800");
        assertEquals(400, response.status());
    }
}
