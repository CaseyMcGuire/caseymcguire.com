// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export const MoviesRoutes = {
  MoviesIndex: routeWithoutParams("/movie_app/movies", { applicationId: "movies", routeId: "MoviesIndex", hasAccessHandler: false }),
  TelevisionIndex: routeWithoutParams("/movie_app/tv", { applicationId: "movies", routeId: "TelevisionIndex", hasAccessHandler: false }),
} as const;

export type MoviesRoute = keyof typeof MoviesRoutes;

/** Parsed context for MoviesIndex; use this type on preload parameters. */
export type MoviesIndexContext = NonNullable<ReturnType<typeof MoviesRoutes.MoviesIndex.parse>>;

/** Parsed context for TelevisionIndex; use this type on preload parameters. */
export type TelevisionIndexContext = NonNullable<ReturnType<typeof MoviesRoutes.TelevisionIndex.parse>>;
