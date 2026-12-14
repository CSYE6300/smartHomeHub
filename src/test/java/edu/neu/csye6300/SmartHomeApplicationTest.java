package edu.neu.csye6300;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Starts the whole Spring context, so CI fails on startup errors such as duplicate routes.
@SpringBootTest
class SmartHomeApplicationTest {
    @Test
    void contextLoads() {
    }
}
