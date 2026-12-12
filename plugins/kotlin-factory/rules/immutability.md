# Immutability

- Declare every property with `val`, in the class body and in the constructor. An object changes state by returning a new instance (`copy`, or a method that builds the next state): `task.complete()` returns a completed `Task`.
- Expose `List`, `Set` and `Map` in public signatures (properties, parameters, return types). A mutable collection stays `private` inside the class that owns it.
- Data classes are immutable (detekt `DataClassShouldBeImmutable`).
- A local `var` inside a function body is allowed when it reads better than a fold; detekt `VarCouldBeVal` flags one that is never reassigned.
- A Konsist test (`ImmutabilityTest`) enforces the first two points and names this rule in its failures.
