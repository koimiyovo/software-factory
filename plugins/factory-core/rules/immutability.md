# Immutability

- Properties are read-only, in the class body and in the constructor. An object changes state by returning a new instance: `task.complete()` returns a completed task.
- Public signatures (properties, parameters, return types) expose read-only collections. A mutable collection stays private inside the class that owns it.
- A local mutable variable inside a function body is allowed when it reads better than a fold; the linter flags one that is never reassigned.
- The language plugin enforces it and names this rule in its failures.
