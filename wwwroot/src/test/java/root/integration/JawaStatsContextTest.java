package root.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import root.controller.IndexController;
import root.service.ParseService;
import root.service.ReportService;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class JawaStatsContextTest {

    @Autowired
    private IndexController indexController;

    @Autowired
    private ReportService reportService;

    @Autowired
    private ParseService parseService;

    @Test
    void contextLoadsWithAllBeans() {
        assertNotNull(indexController);
        assertNotNull(reportService);
        assertNotNull(parseService);
    }
}
