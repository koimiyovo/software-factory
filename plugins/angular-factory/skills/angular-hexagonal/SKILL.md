---
name: angular-hexagonal
description: Place new frontend code in the right feature and layer of a factory Angular module (domain, application, infrastructure, ui), write ports, adapters, components and their tests. Use before adding a screen, a component, a port, an HTTP call or a feature under frontend/.
---

# Angular hexagonal

The frontend mirrors the backend modules on a smaller scale. Each feature lives in `frontend/src/app/features/<feature>/`, named after a business capability in kebab-case (`budget`, `transactions`), never after a technical concern (`http`, `shared`).

## Layers

| Layer | Holds | Example |
|---|---|---|
| `domain` | types and pure functions of the feature, no Angular | `health-status.ts`: `type HealthStatus = 'UP' \| 'DOWN'` |
| `application` | ports as abstract classes, use cases that combine them | `health-gateway.ts`: `abstract class HealthGateway` |
| `infrastructure` | adapters: one class per port and technology, prefixed by it | `http-health-gateway.ts`: `class HttpHealthGateway extends HealthGateway` |
| `ui` | standalone components | `health-badge.ts` |

ESLint `boundaries/dependencies` checks the imports (see the frontend-architecture rule). `src/app` outside `features` is the shell: `app.ts`, `app.routes.ts`, and `app.config.ts`, the composition root that binds each port to its adapter.

## Ports and adapters

- A port is an abstract class, so it is also the dependency injection token: `inject(HealthGateway)`.
- The adapter is `@Injectable()` without `providedIn`; `app.config.ts` provides it: `{ provide: HealthGateway, useClass: HttpHealthGateway }`.
- Only `infrastructure` imports the generated API types (`src/generated/api`) and maps them to domain types. Never edit `src/generated`: change `infrastructure-api/src/main/resources/openapi.yaml`, the build regenerates the types.
- Call the API with relative URLs under `/api/v{n}`; `proxy.conf.json` forwards them in development.

## Components

- Standalone, `ChangeDetectionStrategy.OnPush`, `inject()`, signals: `input()`, `output()`, `computed()`, `toSignal()` for observables from ports.
- A component depends on ports, never on `HttpClient`.
- Inline template when it is short, otherwise `<name>.html` next to the component. Accessible markup: roles, labels, keyboard access (angular-eslint template accessibility rules).
- Styles: the UI option chosen at scaffold time (plain SCSS, Angular Material or Tailwind). Don't add a second UI library.

## Tests (TDD)

Vitest, run by `./mvnw verify`. One `it` per acceptance criterion, named `given … when … then …`, with `// Given`, `// When`, `// Then` blocks (given-when-then skill).

- `ui`: Testing Library (`render`, `screen.getByRole`), with a fake port: `{ provide: HealthGateway, useValue: gatewayReporting('UP') }`. Query by role and accessible name, as a user would.
- `infrastructure`: `provideHttpClient()` and `provideHttpClientTesting()`, then `HttpTestingController` to assert the request and answer it with a payload typed from the generated API.
- `domain` and `application`: plain unit tests, no TestBed.

## Not covered

Authentication, SSR, PWA, end-to-end tests, i18n and deployment are out of the factory's frontend scope for now; raise it with the user before adding one.
