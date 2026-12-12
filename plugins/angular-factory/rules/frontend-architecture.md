# Frontend architecture

`frontend/src/app/features/<feature>/` holds one feature in four layers; ESLint `boundaries/dependencies` fails the build on a wrong import ("Skill angular-hexagonal: ui must not import infrastructure").

| Layer | Holds | May import |
|---|---|---|
| `domain` | types and pure functions of the feature | `domain` |
| `application` | ports (abstract classes) and use cases | `domain`, `application` |
| `infrastructure` | adapters: HTTP gateways using the generated API types | `domain`, `application`, `infrastructure`, `src/generated` |
| `ui` | components and their templates | `domain`, `application`, `ui` |

`src/app/app.config.ts` is the composition root: it binds each port to its adapter (`{ provide: HealthGateway, useClass: HttpHealthGateway }`). Load the `angular-hexagonal` skill before adding a feature, a port, an adapter or a component.
