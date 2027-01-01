/**
 * @generated SignedSource<<c90afe641b776add43264ca6a38787f0>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderInlineDataFragment } from 'relay-runtime';
export type AiChatModel = "CLAUDE_FABLE_5_2" | "CLAUDE_HAIKU_5_5" | "CLAUDE_OPUS_5_6" | "CLAUDE_SONNET_5_6" | "GEMINI_4_CARBON" | "GEMINI_4_NEON" | "GEMINI_HELIUM" | "GPT_6_2_SOL" | "GPT_6_3_ASTRA" | "%future added value";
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
export type AiChatModels_option$data = {
  readonly __typename: "ClaudeFable5_2Option";
  readonly claudeFable5_2DefaultEffort: ClaudeFable5_2Effort;
  readonly claudeFable5_2Efforts: ReadonlyArray<{
    readonly label: string;
    readonly value: ClaudeFable5_2Effort;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "ClaudeHaiku5_5Option";
  readonly claudeHaiku5_5DefaultEffort: ClaudeHaiku5_5Effort;
  readonly claudeHaiku5_5Efforts: ReadonlyArray<{
    readonly label: string;
    readonly value: ClaudeHaiku5_5Effort;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "ClaudeOpus5_6Option";
  readonly claudeOpus5_6DefaultEffort: ClaudeOpus5_6Effort;
  readonly claudeOpus5_6Efforts: ReadonlyArray<{
    readonly label: string;
    readonly value: ClaudeOpus5_6Effort;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "ClaudeSonnet5_6Option";
  readonly claudeSonnet5_6DefaultEffort: ClaudeSonnet5_6Effort;
  readonly claudeSonnet5_6Efforts: ReadonlyArray<{
    readonly label: string;
    readonly value: ClaudeSonnet5_6Effort;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "Gemini4CarbonOption";
  readonly gemini4CarbonDefaultEffort: Gemini4CarbonThinkingLevel;
  readonly gemini4CarbonEfforts: ReadonlyArray<{
    readonly label: string;
    readonly value: Gemini4CarbonThinkingLevel;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "Gemini4NeonOption";
  readonly gemini4NeonDefaultEffort: Gemini4NeonThinkingLevel;
  readonly gemini4NeonEfforts: ReadonlyArray<{
    readonly label: string;
    readonly value: Gemini4NeonThinkingLevel;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "GeminiHeliumOption";
  readonly geminiHeliumDefaultEffort: GeminiHeliumThinkingLevel;
  readonly geminiHeliumEfforts: ReadonlyArray<{
    readonly label: string;
    readonly value: GeminiHeliumThinkingLevel;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "Gpt6_2SolOption";
  readonly gpt6_2SolDefaultEffort: Gpt6_2SolReasoningEffort;
  readonly gpt6_2SolEfforts: ReadonlyArray<{
    readonly label: string;
    readonly value: Gpt6_2SolReasoningEffort;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  readonly __typename: "Gpt6_3AstraOption";
  readonly gpt6_3AstraDefaultEffort: Gpt6_3AstraReasoningEffort;
  readonly gpt6_3AstraEfforts: ReadonlyArray<{
    readonly label: string;
    readonly value: Gpt6_3AstraReasoningEffort;
  }>;
  readonly label: string;
  readonly model: AiChatModel;
  readonly " $fragmentType": "AiChatModels_option";
} | {
  // This will never be '%other', but we need some
  // value in case none of the concrete values match.
  readonly __typename: "%other";
  readonly " $fragmentType": "AiChatModels_option";
};
export type AiChatModels_option$key = {
  readonly " $data"?: AiChatModels_option$data;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatModels_option">;
};

const node: ReaderInlineDataFragment = {
  "kind": "InlineDataFragment",
  "name": "AiChatModels_option"
};

(node as any).hash = "30e965f29f3aa5f68887c69cac3b60a7";

export default node;
