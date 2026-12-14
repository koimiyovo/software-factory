# Dead code

- Delete code nobody uses; git keeps the history. No commented-out code, no "kept for later" types or functions.
- Every production type and top-level function is used by production code. A declaration only tests call is dead: delete it with its tests.
- Every private member, parameter, local variable, import and declared dependency is used.
- Exempt: entry points the framework calls by itself (the `main` function, classes discovered by annotation, lifecycle hooks).
- The language plugin enforces it in the project's build (kotlin-core: Konsist `DeadCodeTest` and detekt; angular-factory: Knip and the TypeScript compiler).
