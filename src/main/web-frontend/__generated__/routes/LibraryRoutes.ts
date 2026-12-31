// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { encodeRouteParam, route, routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export const LibraryRoutes = {
  EditAsset: route(
    "/library/assets/:assetId/edit",
    (params: { assetId: string }) => `/library/assets/${encodeRouteParam(params.assetId)}/edit`,
    { applicationId: "library", routeId: "EditAsset", hasAccessHandler: false },
    [{ name: "assetId", optional: false }]
  ),
  LibraryIndex: routeWithoutParams("/library", { applicationId: "library", routeId: "LibraryIndex", hasAccessHandler: false }),
  ViewAsset: route(
    "/library/assets/:assetId",
    (params: { assetId: string }) => `/library/assets/${encodeRouteParam(params.assetId)}`,
    { applicationId: "library", routeId: "ViewAsset", hasAccessHandler: false },
    [{ name: "assetId", optional: false }]
  ),
} as const;

export type LibraryRoute = keyof typeof LibraryRoutes;

/** Parsed context for EditAsset; use this type on preload parameters. */
export type EditAssetContext = NonNullable<ReturnType<typeof LibraryRoutes.EditAsset.parse>>;

/** Parsed context for LibraryIndex; use this type on preload parameters. */
export type LibraryIndexContext = NonNullable<ReturnType<typeof LibraryRoutes.LibraryIndex.parse>>;

/** Parsed context for ViewAsset; use this type on preload parameters. */
export type ViewAssetContext = NonNullable<ReturnType<typeof LibraryRoutes.ViewAsset.parse>>;
