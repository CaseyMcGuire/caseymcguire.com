// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

type SpaRouteIds = { applicationId: string; routeId: string };

function routeWithoutParams(path: string, ids: SpaRouteIds) {
  return Object.assign(() => path, { path, ...ids });
}

type RouteParamValue = string | number;

function encodeRouteParam(value: RouteParamValue): string {
  return encodeURIComponent(String(value));
}

function route<TParams extends object>(path: string, buildPath: (params: TParams) => string, ids: SpaRouteIds) {
  return Object.assign(buildPath, { path, ...ids });
}

export const WikiRoutes = {
  EditWikiPage: route(
    "/wiki/:wikiId/:pageId/edit",
    (params: { wikiId: string; pageId: string }) => `/wiki/${encodeRouteParam(params.wikiId)}/${encodeRouteParam(params.pageId)}/edit`,
    { applicationId: "wiki", routeId: "EditWikiPage" }
  ),
  NewWikiPage: routeWithoutParams("/wiki/new", { applicationId: "wiki", routeId: "NewWikiPage" }),
  WikiHome: routeWithoutParams("/wiki", { applicationId: "wiki", routeId: "WikiHome" }),
  WikiIndex: route(
    "/wiki/:wikiId",
    (params: { wikiId: string }) => `/wiki/${encodeRouteParam(params.wikiId)}`,
    { applicationId: "wiki", routeId: "WikiIndex" }
  ),
  WikiPage: route(
    "/wiki/:wikiId/:pageId",
    (params: { wikiId: string; pageId: string }) => `/wiki/${encodeRouteParam(params.wikiId)}/${encodeRouteParam(params.pageId)}`,
    { applicationId: "wiki", routeId: "WikiPage" }
  ),
} as const;

export type WikiRoute = keyof typeof WikiRoutes;
