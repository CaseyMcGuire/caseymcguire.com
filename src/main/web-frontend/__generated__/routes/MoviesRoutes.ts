// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

type SpaRouteIds = { applicationId: string; routeId: string };

function routeWithoutParams(path: string, ids: SpaRouteIds) {
  return Object.assign(() => path, { path, ...ids });
}

export const MoviesRoutes = {
  MoviesIndex: routeWithoutParams("/movie_app/movies", { applicationId: "movies", routeId: "MoviesIndex" }),
  TelevisionIndex: routeWithoutParams("/movie_app/tv", { applicationId: "movies", routeId: "TelevisionIndex" }),
} as const;

export type MoviesRoute = keyof typeof MoviesRoutes;
