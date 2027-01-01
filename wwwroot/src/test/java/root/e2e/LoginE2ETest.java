package root.e2e;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;
import root.e2e.support.AbstractE2ETest;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginE2ETest extends AbstractE2ETest {

    @Test
    void unauthenticatedVisitRedirectsToLogin() throws Exception {
        Page page = newPage();
        page.navigate(baseUrl() + "/");
        page.waitForLoadState();
        assertTrue(page.url().contains("/login"), "expected redirect to /login, got " + page.url());
        page.locator("input[name='username']").waitFor();
        screenshot(page, "login-redirect.png");
    }

    @Test
    void wrongCredentialsStayOnLogin() throws Exception {
        Page page = newPage();
        page.navigate(baseUrl() + "/login");
        page.locator("input[name='username']").fill("admin");
        page.locator("input[name='password']").fill("wrong-password");
        page.locator("button[type='submit']").click();
        page.waitForURL("**/login*");
        assertTrue(page.url().contains("/login"), "expected to stay on /login, got " + page.url());
        screenshot(page, "login-invalid.png");
    }

    @Test
    void validCredentialsReachOverview() throws Exception {
        Page page = newPage();
        login(page);
        assertTrue(!page.url().contains("/login"), "expected login to succeed, got " + page.url());
        assertTrue(page.content().contains("Weekly view"));
        screenshot(page, "overview-home.png");
    }
}
