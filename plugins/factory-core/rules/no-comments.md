# No comments

Write code that reads without comments. Make the names, the function boundaries and the types carry the meaning.

- Applies to production code and tests, including doc comments, line comments and block comments.
- Before writing a comment, rename or extract instead: a well-named variable, a small function, a named constant, a closed type (enum, sealed type, union).
- Don't restate what the code does, don't keep commented-out code, don't leave `TODO` notes, don't silence a linter with a comment.
- A comment is allowed only for an exceptional case: a reason the code cannot show (a platform bug worked around, a constraint of an external API, a non-obvious invariant, a security choice). Write it on one line starting with `// Why: ` and say why, never what. Any other comment fails the build, and the review challenges every `// Why:` comment: if the code can say it, the comment goes.
- The `// Given`, `// When` and `// Then` markers of the `given-when-then` skill are part of the test structure, not comments.
- In a project that predates this rule, existing comments stay where they are: remove or convert them only in code you are already changing.
