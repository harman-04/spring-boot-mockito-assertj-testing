// This line declares the package where this file belongs.
// Packages are like folders that organize related classes together.
package com.example.spring_boot_starter_test_testing;

/**
 * This interface defines a simple repository for Task objects.
 *
 * A repository is a design pattern used to separate database operations
 * (like saving and retrieving data) from business logic.
 *
 * In a real Spring Boot application, you would typically extend
 * Spring Data JPA's JpaRepository or CrudRepository to get
 * built-in implementations of these methods.
 *
 * Example:
 * public interface TaskRepository extends JpaRepository<Task, Long> { }
 */
public interface TaskRepository {

    /**
     * Save a Task object to the database (or any storage).
     *
     * @param task - The Task object to save.
     * @return The saved Task object (often with an auto-generated ID).
     */
    Task save(Task task);

    /**
     * Find a Task by its unique ID.
     *
     * @param id - The unique identifier of the Task.
     * @return The Task object if found, otherwise null (or Optional in real-world usage).
     */
    Task findById(Long id);
}