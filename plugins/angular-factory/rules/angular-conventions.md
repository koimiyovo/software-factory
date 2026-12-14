# Angular conventions

How the shared rules apply to the TypeScript of `frontend/`, and what checks them. Every ESLint message names the rule or skill it enforces. Inline `eslint-disable` comments are refused (`noInlineConfig`).

## Block bodies

```ts
// Yes
const total = (items: readonly Item[]): number => {
  return items.reduce((sum, item) => {
    return sum + item.price;
  }, 0);
};

// No
const total = (items: readonly Item[]): number => items.reduce((sum, item) => sum + item.price, 0);
```

Write an explicit return type on functions and methods. ESLint `arrow-body-style` and `@typescript-eslint/explicit-function-return-type`.

## No comments

ESLint `factory/no-comments` refuses every comment other than `// Given`, `// When`, `// Then` and a one-line `// Why: `. JSDoc counts as a comment.

## No default parameters

```ts
// No
function greet(name: UserName, greeting = 'Hello'): string {
```

ESLint `no-restricted-syntax` (Rule no-default-parameters).

## One type per file

One class, component, service or interface per file, named after it in kebab-case (`health-badge.ts` holds `HealthBadge`). ESLint `max-classes-per-file`.

## Immutability

Declare class properties `readonly`; state that changes lives in a `signal()`. Prefer `const`; never reassign a parameter. Expose `readonly T[]` and `ReadonlyMap`. ESLint `no-restricted-syntax` (Rule immutability), `@typescript-eslint/prefer-readonly`, `prefer-const`, `no-param-reassign`.

## Dead code

Knip fails `./mvnw verify` on an unused file, export, dependency or unlisted dependency; TypeScript `noUnusedLocals` and `noUnusedParameters` fail on unused locals and parameters. Delete dead code; don't export something only for a test.

## Stepdown order

ESLint `factory/stepdown`: in a class, each method comes after the first method that calls it; at the top level of a file, each function comes after the first function that calls it.

## Types

TypeScript `strict`, Angular `strictTemplates`, typescript-eslint `strictTypeChecked`: no `any`, no non-null assertion `!`. API payload types come from `src/generated/api` (generated from `openapi.yaml`, never edited, never committed); only `infrastructure` imports them.

## Angular

Standalone components, `ChangeDetectionStrategy.OnPush`, `inject()` instead of constructor injection, signals (`signal`, `computed`, `input`, `output`, `toSignal`) instead of mutable fields, built-in control flow (`@if`, `@for`, `@switch`), no zone.js. Templates follow `@angular-eslint/template` accessibility rules. Colors: text and UI meet WCAG 2.2 AA contrast in the light and the dark scheme, and no information is carried by color alone (add text or an icon next to a red/green status). `frontend/e2e/accessibility.spec.ts` runs axe-core in Chromium on every screen; add each new screen to its `screens` list. Component selectors start with `app-`.
