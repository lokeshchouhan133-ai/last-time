package com.finance.manager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

/**
 * Verifies that the Spring application context loads correctly.
 */
@SpringBootTest
@DirtiesContext
class PersonalFinanceManagerApplicationTest {

    @Test
    void contextLoads() {
        // If the Spring context fails to load, this test will fail.
    }
}
