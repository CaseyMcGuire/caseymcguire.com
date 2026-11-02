// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { encodeRouteParam, route, routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export const WikiRoutes = {
  EditWikiPage: route(
    "/wiki/:wikiId/:pageId/edit",
    (params: { wikiId: string; pageId: string }) => `/wiki/${encodeRouteParam(params.wikiId)}/${encodeRouteParam(params.pageId)}/edit`,
    { applicationId: "wiki", routeId: "EditWikiPage", hasAccessHandler: true },
    [{ name: "wikiId", optional: false }, { name: "pageId", optional: false }]
  ),
  NewWikiPage: routeWithoutParams("/wiki/new", { applicationId: "wiki", routeId: "NewWikiPage", hasAccessHandler: true }),
  WikiHome: routeWithoutParams("/wiki", { applicationId: "wiki", routeId: "WikiHome", hasAccessHandler: false }),
  WikiIndex: route(
    "/wiki/:wikiId",
    (params: { wikiId: string }) => `/wiki/${encodeRouteParam(params.wikiId)}`,
    { applicationId: "wiki", routeId: "WikiIndex", hasAccessHandler: false },
    [{ name: "wikiId", optional: false }]
  ),
  WikiPage: route(
    "/wiki/:wikiId/:pageId",
    (params: { wikiId: string; pageId: string }) => `/wiki/${encodeRouteParam(params.wikiId)}/${encodeRouteParam(params.pageId)}`,
    { applicationId: "wiki", routeId: "WikiPage", hasAccessHandler: false },
    [{ name: "wikiId", optional: false }, { name: "pageId", optional: false }]
  ),
} as const;

export type WikiRoute = keyof typeof WikiRoutes;

/** Parsed context for EditWikiPage; use this type on preload parameters. */
export type EditWikiPageContext = NonNullable<ReturnType<typeof WikiRoutes.EditWikiPage.parse>>;

/** Parsed context for NewWikiPage; use this type on preload parameters. */
export type NewWikiPageContext = NonNullable<ReturnType<typeof WikiRoutes.NewWikiPage.parse>>;

/** Parsed context for WikiHome; use this type on preload parameters. */
export type WikiHomeContext = NonNullable<ReturnType<typeof WikiRoutes.WikiHome.parse>>;

/** Parsed context for WikiIndex; use this type on preload parameters. */
export type WikiIndexContext = NonNullable<ReturnType<typeof WikiRoutes.WikiIndex.parse>>;

/** Parsed context for WikiPage; use this type on preload parameters. */
export type WikiPageContext = NonNullable<ReturnType<typeof WikiRoutes.WikiPage.parse>>;
