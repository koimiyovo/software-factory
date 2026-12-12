# Dead code

- Delete code nobody uses; git keeps the history. No commented-out code, no "kept for later" types or functions.
- Every production class, interface, object and top-level function is used by production code. A declaration only tests call is dead: delete it with its tests.
- Inside a class, every private member, private property, parameter and local variable is used.
- Exempt: the `main` entry point and the classes the framework discovers by annotation (`@SpringBootApplication`, `@RestController`, `@RestControllerAdvice`, `@Configuration`).
- Enforced by the Konsist `DeadCodeTest` (types and top-level functions referenced nowhere else in production) and by detekt `UnusedPrivateMember`, `UnusedPrivateClass`, `UnusedPrivateProperty`, `UnusedParameter`, `UnusedImports` (private code). Both name this rule or the detekt rule in their failures.
