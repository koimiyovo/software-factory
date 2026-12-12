# Architecture boundaries

Projects are hexagonal: `domain` ← `application` ← `infrastructure` ← `app` (or the same layers as packages). Dependencies point inward only. The domain imports no framework (no Ktor, Spring, Javalin, serialization, persistence). See the `hexagonal-architecture` skill. A Konsist test enforces this: never weaken or delete an architecture test to make a build pass.
