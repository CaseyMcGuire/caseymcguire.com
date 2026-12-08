

In order to start:
```
./gradlew bootRun
```

In order to run webpack in development mode:

```
./gradlew webpackDevelopment
```

In order to rebuild relay: 

```
./gradlew buildRelay
```

In order to rebuild database models from the schemas in `submodules/ent-schema`:
```
./gradlew generateEntkt
```

In order to generate a database migration after changing a schema (Docker must be running):
```
./gradlew generateFlywayMigration -Pdescription=describe_the_change
```

In order to regenerate DGS codegen:
```
./gradlew clean generateJava
```

## SPA routing

Routes use `spa-routing` 0.6.0 and `@spa-kit/react-router` 0.4.0. Author route
definitions in `submodules/spa-route-definitions`, then regenerate the client
builders, server configs, and bundle entries:

```sh
./gradlew generateClientRoutes generateServerRoutes generateBundleEntries
```

Path parameters are strings. Convert IDs in the pages or API resolvers that
consume them. Set `generateAccessHandler = true` for routes that need permission
checks, and supply their handlers in the generated config.
Every generated route also needs a frontend `render` configuration.
Pass the render callback's parsed context into the page and use its generated
context type (for example, `EditWikiPageContext`) as the page's props. This keeps
required path parameters typed as strings without handwritten `useParams` types.

Client builders return `{ href, applicationId, routeId }` targets. Use `SpaLink`
and `useSpaNavigate` for these targets; use `.href` when passing a destination to
a browser API or React Router API that expects a URL string. Keep the generated
`route-runtime.ts` alongside the generated route modules.

The shared frontend middleware calls `/__spa/route-decision` for routes with an
access handler. Application access is checked on full page loads; the middleware
rechecks application and route access when it requests a route decision. Failure
decisions redirect to their destination, and transport failures go to `/500`.
The existing `spaRouteResponse` GraphQL query retains its HTTP-shaped response
for compatibility.

Focused routing validation (does not require a database or Docker):

```sh
./gradlew test --tests com.caseymcguiredotcom.routes.SpaRoutingTest
npm run webpack
```


## Installation
1) Set your environment variables by creating a `.env` file based on `.env.example`. 
2) Set up database by running `./bin/setup_database` from project root
