---
name: kotlin-idioms
description: Write idiomatic, safe Kotlin (null safety without !!, immutability, sealed results instead of exceptions for business errors, value classes). Use whenever writing or reviewing Kotlin code.
---

# Kotlin idioms

Applies together with the factory rules (block bodies, no comments, no default parameters, no `!!`).

## Null safety

- Prefer non-null types. Make a value nullable only when absence is a real case of the domain.
- Handle absence explicitly with `?.`, `?:` or `when`. Never `!!`. No `lateinit` in production code.

## Immutability

- `val` over `var`. `List`, `Set`, `Map` over their mutable versions in every public signature.
- Data classes are immutable: change them with `copy`.

## Types carry meaning

- Wrap primitive identifiers and quantities in `@JvmInline value class` (`AccountId`, `Amount`) instead of passing raw `String` or `Long`.
- Closed sets of cases are `enum class` or `sealed interface`, matched with an exhaustive `when` (no `else` branch on a sealed type).

## Errors

- Business failures are values, not exceptions: return a sealed result (`sealed interface TransferResult { data class Done(...); data object InsufficientFunds }`).
- Exceptions are for programming errors and infrastructure failures. Catch them at the edge (adapter or HTTP layer), never `catch (e: Exception)` in the domain.

## Functions and classes

- Small functions with one level of abstraction. Extract and name rather than nest.
- Classes are `final` by default; open them only for a reason. Prefer composition.
- Constructor injection only. No `object` singletons holding state.
- Coroutines: suspend functions for I/O, structured concurrency, no `GlobalScope`, no `runBlocking` outside `main` and tests.

## Collections

- Use the standard operators (`map`, `filter`, `associateBy`, `groupBy`, `sumOf`) over manual loops when it reads better.
- No side effects inside `map` or `filter`.

detekt checks a part of this in the build. The rest is checked in review.
