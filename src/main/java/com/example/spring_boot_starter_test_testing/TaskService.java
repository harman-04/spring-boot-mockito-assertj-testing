// This line declares the package where this file belongs.
// Packages are like folders that organize related classes together.
package com.example.spring_boot_starter_test_testing;

import org.springframework.stereotype.Service;

/**
 * This is a Spring Service class called TaskService.
 *
 * @Service:
 * - Marks this class as a "Service" component in the Spring framework.
 * - Service classes contain business logic (rules and operations).
 * - Spring will automatically detect and manage this class as a bean.
 */
@Service
public class TaskService {

    // Dependency: TaskRepository
    // Declared as final so it must be initialized in the constructor.
    private final TaskRepository taskRepository;

    /**
     * Constructor-based dependency injection.
     *
     * Spring automatically provides an implementation of TaskRepository
     * when creating this TaskService object.
     */
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * This method creates a new Task.
     *
     * Steps:
     * 1. Validate that the title is not null or empty.
     *    - If invalid, throw an IllegalArgumentException.
     * 2. Create a new Task object with:
     *    - id = 1L (hardcoded for now, usually auto-generated in real apps).
     *    - title = provided title.
     *    - completed = false (new tasks start as incomplete).
     * 3. Save the Task using TaskRepository.
     * 4. Return the saved Task.
     *
     * @param title - The title of the task.
     * @return Task - The saved task object.
     */
    public Task createTask(String title) {
        // Step 1: Validate input.
        if (title == null || title.isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }

        // Step 2: Create and save the task.
        return taskRepository.save(new Task(1L, title, false));
    }
}