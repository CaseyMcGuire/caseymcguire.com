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

export const AIChatRoutes = {
  AiChatIndex: routeWithoutParams("/ai_chat", { applicationId: "ai_chat", routeId: "AiChatIndex" }),
  ViewChat: route(
    "/ai_chat/chat/:conversationId",
    (params: { conversationId: string }) => `/ai_chat/chat/${encodeRouteParam(params.conversationId)}`,
    { applicationId: "ai_chat", routeId: "ViewChat" }
  ),
} as const;

export type AIChatRoute = keyof typeof AIChatRoutes;
