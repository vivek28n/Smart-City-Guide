package com.smartcityguide;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("h2")
class SmartCityGuideApplicationTests {

    @Test
    void contextLoads() {
        // Verifies Spring ApplicationContext boots up cleanly with all beans
    }
}
