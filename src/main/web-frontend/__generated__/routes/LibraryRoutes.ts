// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export const LibraryRoutes = {
  LibraryIndex: routeWithoutParams("/library", { applicationId: "library", routeId: "LibraryIndex", hasAccessHandler: false }),
} as const;

export type LibraryRoute = keyof typeof LibraryRoutes;

/** Parsed context for LibraryIndex; use this type on preload parameters. */
export type LibraryIndexContext = NonNullable<ReturnType<typeof LibraryRoutes.LibraryIndex.parse>>;
