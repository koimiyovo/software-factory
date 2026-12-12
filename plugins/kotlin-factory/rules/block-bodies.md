# Block bodies

Write every function and method with a block body (curly braces), never an expression body.

```kotlin
// Yes
fun total(items: List<Item>): Int {
    return items.sumOf { it.price }
}

// No
fun total(items: List<Item>): Int = items.sumOf { it.price }
```

- Applies to production code and tests, including private helpers, overrides and property getters.
- Write an explicit `return` and an explicit return type; use `Unit` implicitly as usual.
- Lambdas and `get() =` one-liners on properties are not functions: leave them as they are.
