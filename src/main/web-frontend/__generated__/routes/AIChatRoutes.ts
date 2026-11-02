// THIS FILE IS GENERATED. DO NOT EDIT BY HAND.
// Run './gradlew generateClientRoutes' to regenerate.

import { encodeRouteParam, route, routeWithoutParams } from "./route-runtime.js";
export type { ParsedRouteValues, RouteTarget } from "./route-runtime.js";

export const AIChatRoutes = {
  AiChatIndex: routeWithoutParams("/ai_chat", { applicationId: "ai_chat", routeId: "AiChatIndex", hasAccessHandler: false }),
  ViewChat: route(
    "/ai_chat/chat/:conversationId",
    (params: { conversationId: string }) => `/ai_chat/chat/${encodeRouteParam(params.conversationId)}`,
    { applicationId: "ai_chat", routeId: "ViewChat", hasAccessHandler: false },
    [{ name: "conversationId", optional: false }]
  ),
} as const;

export type AIChatRoute = keyof typeof AIChatRoutes;

/** Parsed context for AiChatIndex; use this type on preload parameters. */
export type AiChatIndexContext = NonNullable<ReturnType<typeof AIChatRoutes.AiChatIndex.parse>>;

/** Parsed context for ViewChat; use this type on preload parameters. */
export type ViewChatContext = NonNullable<ReturnType<typeof AIChatRoutes.ViewChat.parse>>;
