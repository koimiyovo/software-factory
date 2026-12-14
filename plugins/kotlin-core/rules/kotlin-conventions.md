# Kotlin conventions

How the shared rules apply to Kotlin, and what checks them. Konsist tests live in `architecture-tests`; ktlint and detekt run in the pre-commit hook and in CI. Every Konsist failure names the rule it checks.

## Block bodies

```kotlin
// Yes
fun total(items: List<Item>): Int {
    return items.sumOf { it.price }
}

// No
fun total(items: List<Item>): Int = items.sumOf { it.price }
```

Write an explicit return type. Lambdas and `get() =` one-liners on properties are not functions. Konsist `CodingConventionsTest`.

## No comments

KDoc counts as a comment. Konsist `CodingConventionsTest` fails on any comment other than `// Given`, `// When`, `// Then` and a one-line `// Why: `.

## No default parameters

```kotlin
// No
class Wallet(val name: WalletName, val currency: Currency = Currency.EUR)
```

Applies to data classes too. Don't add `@JvmOverloads`. Konsist `CodingConventionsTest`.

## One type per file

`Account.kt` holds `Account` and nothing else at top level; `AccountId` goes to `AccountId.kt`. Konsist `CodingConventionsTest` and detekt `MatchingDeclarationName`.

## Immutability

Declare every property with `val`. Expose `List`, `Set` and `Map`, never `MutableList`, `MutableSet` or `MutableMap`, in non-private signatures. Data classes are immutable (detekt `DataClassShouldBeImmutable`); a local `var` is allowed (detekt `VarCouldBeVal` flags one never reassigned). Konsist `ImmutabilityTest`.

## Dead code

Konsist `DeadCodeTest`: a production class, interface, object or top-level function referenced nowhere else in production fails. Exempt: `main` and the classes a framework discovers on its own (Spring: `@SpringBootApplication`, `@RestController`, `@RestControllerAdvice`, `@Configuration`). detekt `UnusedPrivateMember`, `UnusedPrivateClass`, `UnusedPrivateProperty`, `UnusedParameter`, `UnusedImports`.

## Stepdown order

Konsist `CodingConventionsTest`: each function comes after the first function that calls it, in a file, a class or an object.
