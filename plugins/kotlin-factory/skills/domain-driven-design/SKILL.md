---
name: domain-driven-design
description: Model business code with Domain-Driven Design (aggregates, entities, value objects, domain exceptions, repositories, commands and queries). Use before adding or changing anything in the domain model or a use case.
---

# Domain-Driven Design

Where each piece goes (modules, ports, adapters, wiring) is the `hexagonal-architecture` skill. This skill is how to model the business inside `domain`. The vocabulary comes from the glossary and the ADRs: grow them with `mattpocock-skills:domain-modeling`.

## Building blocks, in `domain.model.<aggregate>`

| Block | Kotlin shape | Rule |
|---|---|---|
| Value object | `@JvmInline value class TaskTitle(val value: String)` | Immutable, compared by value, validates in `init` and throws an `InvalidValueException` subclass. Invalid means impossible to build. |
| Entity | `class Task(val id: TaskId, ...)` | Has an identity (a value object id). Compared by id. |
| Aggregate root | the entity the outside world talks to | Protects the invariants of everything inside it. Other aggregates hold its id, never the object. |
| Domain exception | `class TaskNotFoundException(id: TaskId) : NotFoundException("Task ${id.value} does not exist.")` | Subclass `InvalidValueException` (400), `NotFoundException` (404) or `ConflictException` (409). The message is for humans and ends up in the problem `detail`. |

```kotlin
@JvmInline
value class TaskTitle(val value: String) {
    init {
        if (value.isBlank() || value.length > MAX_LENGTH) {
            throw InvalidTaskTitleException(value)
        }
    }

    private companion object {
        const val MAX_LENGTH = 200
    }
}
```

## Rules

- **No primitives outside value objects.** `String`, `Int`, `Long`, `UUID`, `Instant`, `BigDecimal`… live only inside a value class or an enum. Entities, commands, queries and port signatures use value objects. A `Boolean` is allowed, but a state with a name is usually an enum. Konsist enforces it.
- **Rich model.** Business rules live in the aggregate (`task.complete(now)`), not in the service. A service loads, asks the aggregate to act, saves, and returns. If a service has an `if` about a business rule, move it into the domain.
- **Change through behaviour.** No public setters, no `var` exposed. A change is a method named after the business action, returning a new instance (`copy`) or changing private state behind it.
- **One repository per aggregate root**, a secondary port named after it (`TaskRepository`), working with whole aggregates and value object ids (`fun findById(id: TaskId): Task?`, `fun save(task: Task)`).
- **Commands and queries** sit next to their use case in `domain.port.primary`: `data class CreateTaskCommand(val title: TaskTitle)`, built from value objects. The HTTP adapter turns a DTO into a command; building the value objects is where raw input gets validated.
- **Time and randomness are ports** (`Clock`, `TaskIdGenerator`), so the domain stays deterministic and testable.
- **One aggregate per transaction.** A use case changes one aggregate; a reaction in another aggregate is a separate step. Domain events are not in the template yet: propose an ADR when a ticket needs one.
- **Words from the glossary.** Class, method and test names use the ubiquitous language. A new business word goes into the glossary in the same PR.

## Testing

- Value objects and aggregates: plain unit tests in `domain`, one behaviour per test (`given-when-then`).
- Services: unit tests in `application` with fakes of the secondary ports (an in-memory `TaskRepository` in the test sources), never mocks of the domain.
