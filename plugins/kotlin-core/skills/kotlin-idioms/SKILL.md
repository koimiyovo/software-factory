---
name: kotlin-idioms
description: Write idiomatic, safe Kotlin (null safety without !!, immutability, exhaustive when on closed types, value classes, error handling). Use whenever writing or reviewing Kotlin code.
---

# Kotlin idioms

Kotlin-specific practices. Naming, function size and reading order are in the `clean-code` skill; the factory rules (block bodies, no comments, no default parameters, no `!!`) apply too.

## Null safety

- Prefer non-null types. Make a value nullable only when absence is a real case of the domain.
- Handle absence explicitly with `?.`, `?:` or `when`. Never `!!`. No `lateinit` in production code.

## Immutability

- `val` over `var`. `List`, `Set`, `Map` over their mutable versions in every public signature. The `immutability` rule gives the details; Konsist and detekt enforce it.
- Data classes are immutable: change them with `copy`.

## Types carry meaning

- Wrap primitive values in `@JvmInline value class` value objects (`AccountId`, `Amount`) instead of passing raw `String` or `Long`; the `domain-driven-design` skill gives the rules (text value objects normalize through a private constructor and an `operator fun invoke`).
- Closed sets of cases are `enum class` or `sealed interface`, matched with an exhaustive `when` (no `else` branch on a sealed type).

## Errors

- A business failure is a domain exception subclassing `InvalidValueException`, `NotFoundException` or `ConflictException` (see `domain-driven-design`). `infrastructure-api` maps them to Problem Details in one place; nothing else catches them.
- A sealed result (`sealed interface TransferResult`) is reserved for a use case whose callers must handle several outcomes as normal flow, decided in the ticket or an ADR.
- Never `catch (e: Exception)` in `domain` or `application`. Infrastructure failures are caught, if at all, in their adapter.

## Classes and concurrency

- Classes are `final` by default; open them only for a reason. Prefer composition.
- No `object` singletons holding state.
- Coroutines: suspend functions for I/O, structured concurrency, no `GlobalScope`, no `runBlocking` outside `main` and tests.

## Collections

- Use the standard operators (`map`, `filter`, `associateBy`, `groupBy`, `sumOf`) over manual loops when it reads better.
- No side effects inside `map` or `filter`.

detekt checks a part of this in the build. The rest is checked in review.
