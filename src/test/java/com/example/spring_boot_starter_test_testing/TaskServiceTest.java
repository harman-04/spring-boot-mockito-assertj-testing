// This line declares the package where this file belongs.
// Packages are like folders that organize related classes together.
package com.example.spring_boot_starter_test_testing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;   // Automatically injects mocked dependencies into the class under test.
import org.mockito.Mock;         // Creates a mock object for dependencies.
import org.mockito.junit.jupiter.MockitoExtension; // Enables Mockito support in JUnit 5.

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;        // Fluent assertions (AssertJ).
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy; // For exception testing.
import static org.mockito.ArgumentMatchers.any;   // Matches any argument in Mockito stubbing.
import static org.mockito.Mockito.when;           // Defines mock behavior.

/**
 * This class tests TaskService using Mockito and AssertJ.
 *
 * @ExtendWith(MockitoExtension.class):
 * - Integrates Mockito with JUnit 5.
 * - Allows use of @Mock and @InjectMocks annotations.
 */
@ExtendWith(MockitoExtension.class)
public class TaskServiceTest {

    /**
     * @Mock:
     * - Creates a mock TaskRepository.
     * - Prevents hitting a real database during tests.
     */
    @Mock
    private TaskRepository taskRepository;

    /**
     * @InjectMocks:
     * - Creates a TaskService object.
     * - Automatically injects the mocked TaskRepository into it.
     */
    @InjectMocks
    private TaskService taskService;

    /**
     * Test #1: Successful Task Creation
     *
     * Steps:
     * 1. Define mock behavior: when save() is called, return a mock Task.
     * 2. Call createTask() with a valid title.
     * 3. Verify the returned Task is correct.
     */
    @Test
    void shouldCreateTaskSuccessful() {
        // Step 1: Define mock behavior.
        Task mockTask = new Task(1L, "Learn Testing", false);
        when(taskRepository.save(any(Task.class))).thenReturn(mockTask);

        // Step 2: Call the service method.
        Task created = taskService.createTask("Learn Testing");

        // Step 3: Verify results using AssertJ.
        assertThat(created).isNotNull();
        assertThat(created.tittle()).isEqualTo("Learn Testing");
        assertThat(created.completed()).isFalse();
    }

    /**
     * Test #2: Exception Handling
     *
     * Steps:
     * 1. Call createTask() with an empty title.
     * 2. Verify that IllegalArgumentException is thrown.
     * 3. Check that the exception message matches "Title cannot be empty".
     */
    @Test
    void shouldThrowExceptionWhenTitleIsEmpty() {
        assertThatThrownBy(() -> taskService.createTask(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Title cannot be empty");
    }
}