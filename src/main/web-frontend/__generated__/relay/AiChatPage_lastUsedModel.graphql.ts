/**
 * @generated SignedSource<<11dcb1fe3079e1a7336fe116fb6eacf2>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderInlineDataFragment } from 'relay-runtime';
export type ClaudeFable5_2Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeHaiku5_5Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeOpus5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeSonnet5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gemini4CarbonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type Gemini4NeonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type GeminiHeliumThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "MINIMAL" | "%future added value";
export type Gpt6_2SolReasoningEffort = "HIGH" | "LOW" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gpt6_3AstraReasoningEffort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
import { FragmentRefs } from "relay-runtime";
export type AiChatPage_lastUsedModel$data = {
  readonly __typename: "ClaudeFable5_2MessageModel";
  readonly claudeFable5_2Effort: ClaudeFable5_2Effort | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "ClaudeHaiku5_5MessageModel";
  readonly claudeHaiku5_5Effort: ClaudeHaiku5_5Effort | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "ClaudeOpus5_6MessageModel";
  readonly claudeOpus5_6Effort: ClaudeOpus5_6Effort | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "ClaudeSonnet5_6MessageModel";
  readonly claudeSonnet5_6Effort: ClaudeSonnet5_6Effort | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "Gemini4CarbonMessageModel";
  readonly gemini4CarbonEffort: Gemini4CarbonThinkingLevel | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "Gemini4NeonMessageModel";
  readonly gemini4NeonEffort: Gemini4NeonThinkingLevel | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "GeminiHeliumMessageModel";
  readonly geminiHeliumEffort: GeminiHeliumThinkingLevel | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "Gpt6_2SolMessageModel";
  readonly gpt6_2SolEffort: Gpt6_2SolReasoningEffort | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  readonly __typename: "Gpt6_3AstraMessageModel";
  readonly gpt6_3AstraEffort: Gpt6_3AstraReasoningEffort | null | undefined;
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
} | {
  // This will never be '%other', but we need some
  // value in case none of the concrete values match.
  readonly __typename: "%other";
  readonly " $fragmentType": "AiChatPage_lastUsedModel";
};
export type AiChatPage_lastUsedModel$key = {
  readonly " $data"?: AiChatPage_lastUsedModel$data;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatPage_lastUsedModel">;
};

const node: ReaderInlineDataFragment = {
  "kind": "InlineDataFragment",
  "name": "AiChatPage_lastUsedModel"
};

(node as any).hash = "d155c13657587b3ab6452031da740abf";

export default node;
