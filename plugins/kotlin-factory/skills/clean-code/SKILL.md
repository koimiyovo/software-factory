---
name: clean-code
description: Write and refactor code so it reads like a book (intention-revealing names, small functions with one level of abstraction, stepdown order, no comments, single responsibility). Use whenever writing, refactoring or reviewing code.
---

# Clean code

The goal: someone who has never seen the file reads it top to bottom, once, and understands what it does and why, without a comment and without jumping around. The `read-like-a-book` and `no-comments` rules are the short version; this is the how.

## Names

- **Reveal intent.** A name says why it exists, what it does and how it is used: `elapsedDays`, not `d`; `activeTasksOf(owner)`, not `getList(o)`.
- **Use the domain's words.** Classes, functions and tests use the glossary's terms, the same word for the same idea everywhere. A new concept gets a glossary entry, not a synonym.
- **Classes are nouns, functions are verbs.** `TaskTitle`, `CreateTaskService`; `complete()`, `findById()`, `isOverdue()`. Booleans read as questions: `isEmpty`, `hasExpired`, `canBeClosed`.
- **No noise.** No `Manager`, `Helper`, `Util`, `Data`, `Info`, `Impl`, `tmp`, no abbreviations, no type in the name. If you can't find a good name, the thing probably does too much: split it.
- **Length follows scope.** A lambda parameter can be short (`task`); a public function or a constant gets a complete phrase.
- **Pronounceable and searchable.** Named constants instead of magic numbers (`MAX_TITLE_LENGTH`, not `200`).

## Functions

- **Small, and doing one thing.** If you can extract a function with a name that is not a restatement of its body, the original did more than one thing.
- **One level of abstraction.** A function either orchestrates well-named steps or does low-level work, never both.
- **Stepdown order.** The caller first, then the functions it calls, in the order it calls them (Konsist checks it). Reading the file is reading the story, then zooming into each chapter.
- **Few arguments.** Zero to two is the norm; three or more asks for a parameter object (a command, a value object).
- **No flag arguments.** `render(isSummary = true)` is two functions: `renderSummary()`, `renderDetails()`.
- **Command-query separation.** A function either changes state or answers a question, not both.
- **No hidden side effects.** A function named `checkPassword` does not also start a session.
- **Fail fast at the edge**, early `return` over nested `if`s.

## Classes

- **Single responsibility.** One reason to change. A class you can't describe in one sentence without "and" is two classes.
- **Small, cohesive.** Fields are used by most of the functions; if a group of functions uses its own fields, extract it.
- **Tell, don't ask.** Ask the aggregate to act (`task.complete(now)`) rather than reading its state and deciding outside.
- **Depend on abstractions at boundaries** (ports), on concrete classes inside a module.

## Readability over cleverness

- Prefer the obvious version to the shortest one. A chain of five scope functions is not more readable than three named values.
- Explaining variables: name the intermediate result instead of commenting the expression.
- Remove dead code, unused parameters and speculative generality (YAGNI). Duplicated knowledge is extracted (DRY), duplicated-looking code that changes for different reasons is not.
- Leave the code a little cleaner than you found it, inside the scope of the ticket.

## When reviewing

For each finding, quote the line and propose the better name or the extraction. Naming and reading order findings are "should fix", never optional nits.
