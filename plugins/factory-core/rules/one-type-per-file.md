# One type per file

Each source file declares at most one top-level class, interface, object or enum, and the file is named after it.

- Nested types and the cases of a closed type declared inside their parent stay in the parent's file.
- Top-level functions and constants may sit next to the type they serve, or in a file of their own named after what they do.
- The language plugin enforces it and gives the naming convention of its files.
