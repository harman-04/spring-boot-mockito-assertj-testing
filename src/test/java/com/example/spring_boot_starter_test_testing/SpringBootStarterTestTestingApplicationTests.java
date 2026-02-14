// This line declares the package where this file belongs.
// Packages are like folders that organize related classes together.
package com.example.spring_boot_starter_test_testing;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * This is a Spring Boot test class.
 *
 * @SpringBootTest:
 * - Tells Spring Boot to start the full application context for testing.
 * - It loads all beans, configurations, and environment settings.
 * - Useful for integration testing (testing how components work together).
 */
@SpringBootTest
class SpringBootStarterTestTestingApplicationTests {

    /**
     * @MockitoBean:
     * - Creates a Mockito mock for TaskRepository.
     * - This replaces the real TaskRepository bean in the Spring context.
     * - Useful when you don’t want to connect to a real database during tests.
     * - Instead, you can define mock behavior for repository methods.
     */
    @MockitoBean
    private TaskRepository taskRepository;

    /**
     * This test checks if the Spring application context loads successfully.
     *
     * If the context fails to start (due to misconfiguration, missing beans, etc.),
     * this test will fail.
     *
     * It’s a basic "smoke test" to ensure the application wiring is correct.
     */
    @Test
    void contextLoads() {
        // No logic needed here.
        // If the application context starts without errors, the test passes.
    }
}