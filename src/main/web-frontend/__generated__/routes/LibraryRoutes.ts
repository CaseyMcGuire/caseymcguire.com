// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { appendQueryString, createRouteParser, createRouteTarget, encodeRouteParam, readQueryString, route, routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export enum EditAssetQueryStringKey {
  FROM = "from",
}
export type EditAssetQueryString = { from?: string };

export const LibraryRoutes = {
  EditAsset: Object.assign(
    (params: { assetId: string }, queryString: EditAssetQueryString = {}) => createRouteTarget(
      appendQueryString(`/library/assets/${encodeRouteParam(params.assetId)}/edit`, queryString, [{ name: EditAssetQueryStringKey.FROM, optional: true, repeated: false }]),
      { applicationId: "library", routeId: "EditAsset" }
    ),
    {
      path: "/library/assets/:assetId/edit", ...{ applicationId: "library", routeId: "EditAsset", hasAccessHandler: false },
      queryString: (search: URLSearchParams) => readQueryString(search, Object.values(EditAssetQueryStringKey)),
      parse: createRouteParser<{ assetId: string }, EditAssetQueryString, readonly ["library", "EditAsset"]>([{ name: "assetId", optional: false }], [{ name: EditAssetQueryStringKey.FROM, optional: true, repeated: false }])
    }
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
