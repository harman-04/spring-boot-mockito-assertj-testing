// This line declares the package where this file belongs.
// Packages are like folders that organize related classes together.
package com.example.spring_boot_starter_test_testing;

/**
 * This is a Java "record" called Task.
 *
 * Records are a special type of class introduced in Java 14 (finalized in Java 16).
 * They are mainly used to hold immutable data (like DTOs or simple models).
 *
 * Records automatically generate:
 * - A constructor with all fields
 * - Getter methods for each field
 * - equals(), hashCode(), and toString() methods
 *
 * So you don’t have to write all the boilerplate code yourself.
 */
public record Task(
        Long id,        // Unique identifier for the task (like a primary key).
        String tittle,  // The title/description of the task (note: "tittle" looks like a typo, should be "title").
        boolean completed // Status of the task: true if completed, false if pending.
) {
    // No need to write getters, setters, or constructors.
    // Java automatically provides them for you in a record.
}