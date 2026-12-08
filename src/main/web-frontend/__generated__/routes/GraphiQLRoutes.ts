// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export const GraphiQLRoutes = {
  GraphiqlIndex: routeWithoutParams("/graphiql", { applicationId: "graphiql", routeId: "GraphiqlIndex", hasAccessHandler: false }),
} as const;

export type GraphiQLRoute = keyof typeof GraphiQLRoutes;

/** Parsed context for GraphiqlIndex; use this type on preload parameters. */
export type GraphiqlIndexContext = NonNullable<ReturnType<typeof GraphiQLRoutes.GraphiqlIndex.parse>>;
