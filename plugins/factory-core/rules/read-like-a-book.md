# Code reads like a book

A reader goes through a file from top to bottom, like a story, without jumping back and forth or guessing what a name means.

- **Stepdown order**: each function comes after the first function that calls it. The public entry point sits at the top, the details it delegates to follow, in the order they are called. The language plugin enforces it for the functions of a file, a class or an object (kotlin-core, also for Android: Konsist `CodingConventionsTest`; angular-factory: an ESLint rule).
- **Names tell the story**: a class is a noun from the glossary (`Task`, `TaskTitle`), a function is a verb phrase saying what it does (`completeTask`, `isOverdue`), a boolean reads as a question (`isActive`, `hasExpired`). No abbreviations, no technical noise (`data`, `info`, `manager`, `helper`, `util`, `tmp`), no type in the name (`taskList`, `titleString`).
- **One level of abstraction per function**: a high-level function reads as a sequence of well-named steps; the details live in the functions below it.
- If a name needs a comment to be understood, rename it. See the `clean-code` skill.
