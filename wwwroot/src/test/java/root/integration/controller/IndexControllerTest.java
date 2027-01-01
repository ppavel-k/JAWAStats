package root.integration.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class IndexControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedRequestRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void unauthenticatedYearRequestRedirectsToLogin() throws Exception {
        mockMvc.perform(get("/year/2025"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser
    void authenticatedRequestShowsOverview() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Weekly view")));
    }

    @Test
    @WithMockUser
    void year2025ShowsFixtureData() throws Exception {
        mockMvc.perform(get("/year/2025"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("vse.abamo.eu")))
                .andExpect(content().string(containsString("octobre")))
                .andExpect(content().string(containsString("novembre")));
    }

    @Test
    @WithMockUser
    void invalidYearIsRejected() throws Exception {
        mockMvc.perform(get("/year/1800"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/year/2101"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void indexHtmlRedirectsToRoot() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void staticAssetsArePublic() throws Exception {
        mockMvc.perform(get("/css/main.css"))
                .andExpect(status().isOk());
    }
}
