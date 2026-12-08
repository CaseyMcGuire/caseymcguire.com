// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { appendQueryString, createRouteParser, createRouteTarget, encodeRouteParam, readQueryString, route, routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export enum LoginQueryStringKey {
  RETURNTO = "returnTo",
}
export type LoginQueryString = { returnTo?: string };

export const CaseyMcGuireRoutes = {
  BlogIndex: routeWithoutParams("/", { applicationId: "casey_mcguire", routeId: "BlogIndex", hasAccessHandler: false }),
  EditPost: route(
    "/posts/:id/edit",
    (params: { id: string }) => `/posts/${encodeRouteParam(params.id)}/edit`,
    { applicationId: "casey_mcguire", routeId: "EditPost", hasAccessHandler: true },
    [{ name: "id", optional: false }]
  ),
  InternalServerError: routeWithoutParams("/500", { applicationId: "casey_mcguire", routeId: "InternalServerError", hasAccessHandler: false }),
  Login: Object.assign(
    (queryString: LoginQueryString = {}) => createRouteTarget(
      appendQueryString(`/login`, queryString, [{ name: LoginQueryStringKey.RETURNTO, optional: true, repeated: false }]),
      { applicationId: "casey_mcguire", routeId: "Login" }
    ),
    {
      path: "/login", ...{ applicationId: "casey_mcguire", routeId: "Login", hasAccessHandler: false },
      queryString: (search: URLSearchParams) => readQueryString(search, Object.values(LoginQueryStringKey)),
      parse: createRouteParser<{  }, LoginQueryString, readonly ["casey_mcguire", "Login"]>([], [{ name: LoginQueryStringKey.RETURNTO, optional: true, repeated: false }])
    }
  ),
  NewPost: routeWithoutParams("/posts/new", { applicationId: "casey_mcguire", routeId: "NewPost", hasAccessHandler: true }),
  NftPreview: routeWithoutParams("/nft-preview", { applicationId: "casey_mcguire", routeId: "NftPreview", hasAccessHandler: false }),
  NotFound: routeWithoutParams("/404", { applicationId: "casey_mcguire", routeId: "NotFound", hasAccessHandler: false }),
  PostsIndex: routeWithoutParams("/posts", { applicationId: "casey_mcguire", routeId: "PostsIndex", hasAccessHandler: false }),
  Projects: routeWithoutParams("/projects", { applicationId: "casey_mcguire", routeId: "Projects", hasAccessHandler: false }),
  Register: routeWithoutParams("/register", { applicationId: "casey_mcguire", routeId: "Register", hasAccessHandler: false }),
  Resume: routeWithoutParams("/resume", { applicationId: "casey_mcguire", routeId: "Resume", hasAccessHandler: false }),
  Tetris: routeWithoutParams("/tetris", { applicationId: "casey_mcguire", routeId: "Tetris", hasAccessHandler: false }),
  ViewPost: route(
    "/posts/:id",
    (params: { id: string }) => `/posts/${encodeRouteParam(params.id)}`,
    { applicationId: "casey_mcguire", routeId: "ViewPost", hasAccessHandler: false },
    [{ name: "id", optional: false }]
  ),
  ViewPostsPage: route(
    "/posts/page/:id",
    (params: { id: string }) => `/posts/page/${encodeRouteParam(params.id)}`,
    { applicationId: "casey_mcguire", routeId: "ViewPostsPage", hasAccessHandler: false },
    [{ name: "id", optional: false }]
  ),
} as const;

export type CaseyMcGuireRoute = keyof typeof CaseyMcGuireRoutes;

/** Parsed context for BlogIndex; use this type on preload parameters. */
export type BlogIndexContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.BlogIndex.parse>>;

/** Parsed context for EditPost; use this type on preload parameters. */
export type EditPostContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.EditPost.parse>>;

/** Parsed context for InternalServerError; use this type on preload parameters. */
export type InternalServerErrorContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.InternalServerError.parse>>;

/** Parsed context for Login; use this type on preload parameters. */
export type LoginContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.Login.parse>>;

/** Parsed context for NewPost; use this type on preload parameters. */
export type NewPostContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.NewPost.parse>>;

/** Parsed context for NftPreview; use this type on preload parameters. */
export type NftPreviewContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.NftPreview.parse>>;

/** Parsed context for NotFound; use this type on preload parameters. */
export type NotFoundContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.NotFound.parse>>;

/** Parsed context for PostsIndex; use this type on preload parameters. */
export type PostsIndexContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.PostsIndex.parse>>;

/** Parsed context for Projects; use this type on preload parameters. */
export type ProjectsContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.Projects.parse>>;

/** Parsed context for Register; use this type on preload parameters. */
export type RegisterContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.Register.parse>>;

/** Parsed context for Resume; use this type on preload parameters. */
export type ResumeContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.Resume.parse>>;

/** Parsed context for Tetris; use this type on preload parameters. */
export type TetrisContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.Tetris.parse>>;

/** Parsed context for ViewPost; use this type on preload parameters. */
export type ViewPostContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.ViewPost.parse>>;

/** Parsed context for ViewPostsPage; use this type on preload parameters. */
export type ViewPostsPageContext = NonNullable<ReturnType<typeof CaseyMcGuireRoutes.ViewPostsPage.parse>>;
