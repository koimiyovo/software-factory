# No default parameters

Never give a parameter a default value, in functions, methods or constructors. The caller passes every argument explicitly.

- Applies to production code and tests, including private helpers and test builders.
- If two call shapes are needed, write two named functions, not a default.
- Optional (nullable) parameters are fine, but they must be passed explicitly too.
