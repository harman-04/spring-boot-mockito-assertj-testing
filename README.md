

#  Spring Boot Testing: Mockito & AssertJ

## Overview

In a real application, the `TaskService` depends on a `TaskRepository` that talks to a database. We don't want to start a whole database just to test a single method in the service. This project uses **Mocking** to simulate the repository's behavior, making tests fast and deterministic.

---

##  Core Concepts

### 1. Mocking with Mockito

We use `@Mock` to create a "dummy" version of the `TaskRepository`.

* **Stubbing**: Using `when(...).thenReturn(...)`, we tell the mock exactly how to behave. In your code, you told the mock: *"Whenever `save()` is called with any Task, return this specific `mockTask`."*
* **`@InjectMocks`**: This tells Mockito to create the `TaskService` and automatically plug our `@Mock` repository into its constructor.

### 2. Fluent Assertions with AssertJ

Instead of the standard JUnit `assertEquals`, you are using **AssertJ**.

* **Readability**: `assertThat(created).isNotNull()` reads like an English sentence.
* **Exception Testing**: `assertThatThrownBy()` is a powerful way to verify that your code fails correctly when given bad input (like an empty title).

### 3. @SpringBootTest vs MockitoExtension

You have two types of tests here:

* **`TaskServiceTest`**: Uses `@ExtendWith(MockitoExtension.class)`. This is a pure Unit Test. It doesn't load the Spring context, so it’s incredibly fast.
* **`SpringBootStarterTestTestingApplicationTests`**: Uses `@SpringBootTest`. This is an Integration Test. It starts the entire Spring Application Context to ensure all beans are wired correctly.

---
This is a great example of a pure unit test for a service layer in Spring Boot, using JUnit 5, Mockito, and AssertJ.

The key takeaway here is that **no Spring Context is loaded** for the `TaskServiceTest`. It runs very fast because it directly instantiates the service and mocks its only dependency (`TaskRepository`).

Here are the architectural and sequence diagrams illustrating this testing setup.

### 1. High-Level Testing Architecture Diagram

This diagram shows the relationship between your test class, the component being tested (System Under Test - SUT), and the mocked dependencies during the execution of `TaskServiceTest`.

**Key Concepts:**

* **`@Mock`:** Mockito creates a proxy object for the `TaskRepository` interface. It has no real implementation; it only does what the test tells it to do.
* **`@InjectMocks`:** Mockito creates a *real* instance of `TaskService` and tries to inject the created mocks into its constructor.

```mermaid
graph TD
    subgraph Junit_Env ["JUnit 5 Test Execution Environment"]
        TestClass["TaskServiceTest Class<br/>(@ExtendWith MockitoExtension)"]

        subgraph Mocks_Container ["Mocks (Controlled Behavior)"]
            MockRepo["Mock TaskRepository<br/>(@Mock)"]
        end

        subgraph SUT ["System Under Test (SUT)"]
            RealService["Real TaskService Instance<br/>(@InjectMocks)"]
        end

    %% Relationships
        TestClass -- "1. Define behavior (when/thenReturn)" --> MockRepo
        TestClass -- "2. Call method" --> RealService
        RealService -- "3. Call dependency (Intercepted)" --> MockRepo
        MockRepo -- "4. Return canned response" --> RealService
        RealService -- "5. Return result" --> TestClass
        TestClass -- "6. Verify result (AssertJ)" --> RealService
    end

%% UNIVERSAL THEME STYLING
    style TestClass fill:#c8e6c9,stroke:#1b5e20,stroke-width:2px,color:#000
    style MockRepo fill:#fff9c4,stroke:#fbc02d,stroke-dasharray: 5 5,stroke-width:2px,color:#000
    style RealService fill:#bbdefb,stroke:#0d47a1,stroke-width:2px,color:#000
    style Junit_Env fill:#f5f5f5,stroke:#9e9e9e,color:#000
```

---

### 2. Sequence Diagram: Successful Task Creation Test

This diagram details the flow of the `shouldCreateTaskSuccessful()` test method.

**Key Takeaway:** The critical part is step 3, where the test "trains" the mock repository to know what to return when called.

```mermaid
sequenceDiagram
    autonumber
    participant Tester as "JUnit / Test Method"
    participant SUT as "TaskService (SUT)"
    participant MockRepo as "TaskRepository (Mock)"

    Note over Tester, MockRepo: 🛠️ SETUP: @InjectMocks injects MockRepo into SUT

    Note over Tester, MockRepo: 🟦 PHASE 1: ARRANGE (Training)
    Tester->>MockRepo: when(save).thenReturn(mockTask)

    Note over Tester, MockRepo: 🟧 PHASE 2: ACT (Execution)
    Tester->>SUT: createTask("Learn Testing")
    activate SUT
    SUT->>SUT: Internal Logic (Validation)

    Svc->>MockRepo: save(newTask)
    activate MockRepo
    Note right of MockRepo: Intercepts & returns<br/>canned response
    MockRepo-->>SUT: return mockTask
    deactivate MockRepo

    SUT-->>Tester: return taskObject
    deactivate SUT

    Note over Tester, MockRepo: 🟩 PHASE 3: ASSERT (Verification)
    Tester->>Tester: assertThat(result).isNotNull()
    Tester->>Tester: assertThat(title).isEqualTo("Learn Testing")
```

---

### 3. Sequence Diagram: Validation Failure Test

This diagram details the flow of the `shouldThrowExceptionWhenTitleIsEmpty()` test method.

**Key Takeaway:** Because the validation fails early in the `TaskService`, the `TaskRepository` mock is **never called**. This focuses purely on the service's internal logic.

```mermaid
sequenceDiagram
    autonumber
    participant Tester as "JUnit / AssertJ"
    participant SUT as "TaskService (SUT)"
    participant MockRepo as "TaskRepository (Mock)"

    Note over Tester, MockRepo: 🔴 SCENARIO: shouldThrowExceptionWhenTitleIsEmpty

    Note over Tester, SUT: Phase: ACT & ASSERT (Combined)

    Tester->>SUT: createTask("")
    activate SUT

    Note right of SUT: Validation Logic

    alt Title is Empty/Null
        SUT->>SUT: throw IllegalArgumentException
        Svc-->>Tester: Propagate Exception
    else Title is Valid
        Note right of SUT: (Flow would continue to Repo)
    end

    deactivate SUT

    Note right of Tester: 🔎 JUnit/AssertJ Catches Exception
    Tester->>Tester: isInstanceOf(IllegalArgumentException.class)
    Tester->>Tester: hasMessage("Title cannot be empty")

    Note over SUT, MockRepo: ⚡ RESULT: MockRepo was NEVER called (Circuit Break)

```
## Component Reference

### `Task.java` (The Record)

Using a **Java Record** here is a perfect choice. Since tasks are simple data carriers, the record provides `id()`, `tittle()`, and `completed()` methods automatically while keeping the object immutable.

### `TaskService.java`

Contains the "Business Rule": A task must have a title. If it doesn't, it throws an `IllegalArgumentException`. The test suite specifically verifies this logic.

---

##  Execution Flow of a Mocked Test

1. **Arrange**: Create a `mockTask` and define the repository behavior using `when()`.
2. **Act**: Call `taskService.createTask("Learn Testing")`.
3. **Assert**: Use `assertThat()` to verify the service returned what we expected and handled the mock data correctly.

---

##  Key Takeaways

* **Isolation**: You can test the `TaskService` even if the `TaskRepository` hasn't been implemented yet (it's just an interface!).
* **Speed**: Pure Mockito tests (`@ExtendWith`) are much faster than `@SpringBootTest` because they don't overhead the Spring framework.
* **Safety**: By testing the `IllegalArgumentException` path, you ensure your service protects the database from "dirty" or invalid data.

### Task (record)
- ***Record vs Class:** A `record` is a shortcut for creating simple data-holder classes.
- **Automatic Methods:** You don’t need to manually write getters, `toString()`, or `equals()` — Java does it for you.
- **Immutability:** Records are immutable — once created, their values cannot be changed.
- **DTO Purpose:** This `Task` record is perfect for representing simple data like tasks in a to-do list or project management system.

### TaskRepository (`fake not real jpa or other that connected with database. As for testing purpose only`)
- **Repository Pattern:** Separates data access logic from business logic.
- **Interface:** Defines methods but doesn’t provide implementation — the actual logic is written elsewhere (or auto-generated by Spring Data JPA).
- **save():** Used to insert or update a record in the database.
- **findById():** Used to retrieve a record by its primary key.
- **Spring Data JPA:** In real projects, you usually extend `JpaRepository<Task, Long>` instead of writing these methods manually.

### TaskService
- **Service Layer:** Contains business logic (rules for creating tasks).
- **Dependency Injection:** Spring automatically provides `TaskRepository` when creating `TaskService`.
- **Validation:** Ensures `task` titles are not empty before saving.
- **Task Creation:** New tasks start with `completed = false`.
- **Hardcoded ID:** Right now, `id = 1L` is fixed. In real applications, IDs are usually auto-generated by the database.

### SpringBootStarterTestTestingApplication
- **Spring Boot Application:** This is the "main class" that starts your microservice.
- **@SpringBootApplication:** Combines configuration, auto-setup, and component scanning.
- **SpringApplication.run():** Actually starts the application and embedded server.
- **Microservice Role:** Without this class, your service won’t start — it’s the entry point.

### SpringBootStarterTestTestingApplicationTests
- **@SpringBootTest:** Boots up the entire Spring context for testing.
- **@MockitoBean:** Replaces a real bean with a Mockito mock (so you can test without hitting a real DB).
- **contextLoads() Test:** A simple test that ensures the application starts correctly.
- **Purpose:** This is often the first test in a Spring Boot project to confirm basic setup.

### TaskServiceTest
- **Mockito:**
  - `@Mock:` Creates fake dependencies.
  - `@InjectMocks:` Injects mocks into the class under test.
  - `when(...).thenReturn(...):` Defines mock behavior.
- **AssertJ:**
  - `assertThat():` Fluent, readable assertions.
  - `assertThatThrownBy():` Checks exceptions and their messages.
- **Unit Testing Goal:**
  - Verify both **happy path** (valid task creation) and **error path** (invalid input).
---
## Example Output when running tests:
```
✔ TaskServiceTest
    ✔ shouldCreateTaskSuccessful
    ✔ shouldThrowExceptionWhenTitleIsEmpty 
```

