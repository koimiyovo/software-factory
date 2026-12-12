# Block bodies

Write every function and method with a block body (curly braces) and an explicit `return`, never an expression body. A reader always finds the result after a `return`.

- Applies to production code and tests, including private helpers, overrides and test helpers.
- The language plugin says what counts as a function and enforces it (kotlin-factory: Konsist; angular-factory: ESLint).
