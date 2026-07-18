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

export const CaseyMcGuireRoutes = {
  BlogIndex: routeWithoutParams("/", { applicationId: "casey_mcguire", routeId: "BlogIndex" }),
  EditPost: route(
    "/posts/:id/edit",
    (params: { id: number }) => `/posts/${encodeRouteParam(params.id)}/edit`,
    { applicationId: "casey_mcguire", routeId: "EditPost" }
  ),
  InternalServerError: routeWithoutParams("/500", { applicationId: "casey_mcguire", routeId: "InternalServerError" }),
  Login: routeWithoutParams("/login", { applicationId: "casey_mcguire", routeId: "Login" }),
  NewPost: routeWithoutParams("/posts/new", { applicationId: "casey_mcguire", routeId: "NewPost" }),
  NftPreview: routeWithoutParams("/nft-preview", { applicationId: "casey_mcguire", routeId: "NftPreview" }),
  NotFound: routeWithoutParams("/404", { applicationId: "casey_mcguire", routeId: "NotFound" }),
  PostsIndex: routeWithoutParams("/posts", { applicationId: "casey_mcguire", routeId: "PostsIndex" }),
  Projects: routeWithoutParams("/projects", { applicationId: "casey_mcguire", routeId: "Projects" }),
  Register: routeWithoutParams("/register", { applicationId: "casey_mcguire", routeId: "Register" }),
  Resume: routeWithoutParams("/resume", { applicationId: "casey_mcguire", routeId: "Resume" }),
  Tetris: routeWithoutParams("/tetris", { applicationId: "casey_mcguire", routeId: "Tetris" }),
  ViewPost: route(
    "/posts/:id",
    (params: { id: number }) => `/posts/${encodeRouteParam(params.id)}`,
    { applicationId: "casey_mcguire", routeId: "ViewPost" }
  ),
  ViewPostsPage: route(
    "/posts/page/:id",
    (params: { id: number }) => `/posts/page/${encodeRouteParam(params.id)}`,
    { applicationId: "casey_mcguire", routeId: "ViewPostsPage" }
  ),
} as const;

export type CaseyMcGuireRoute = keyof typeof CaseyMcGuireRoutes;
