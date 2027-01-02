/**
 * @generated SignedSource<<c5b3374278fa0c01a128a7e1bc73b268>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderInlineDataFragment } from 'relay-runtime';
export type AiChatModel = "CLAUDE_FABLE_5_2" | "CLAUDE_HAIKU_5_5" | "CLAUDE_OPUS_5_6" | "CLAUDE_SONNET_5_6" | "GEMINI_4_CARBON" | "GEMINI_4_NEON" | "GEMINI_HELIUM" | "GPT_6_2_SOL" | "GPT_6_3_ASTRA" | "%future added value";
export type AiChatProvider = "CHATGPT" | "CLAUDE" | "GEMINI" | "%future added value";
import { FragmentRefs } from "relay-runtime";
export type AiChatModels_config$data = {
  readonly defaultModel: AiChatModel | null | undefined;
  readonly modelGroups: ReadonlyArray<{
    readonly models: ReadonlyArray<{
      readonly model: AiChatModel;
      readonly " $fragmentSpreads": FragmentRefs<"AiChatModels_option">;
    }>;
    readonly provider: AiChatProvider;
  }>;
  readonly " $fragmentType": "AiChatModels_config";
};
export type AiChatModels_config$key = {
  readonly " $data"?: AiChatModels_config$data;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatModels_config">;
};

const node: ReaderInlineDataFragment = {
  "kind": "InlineDataFragment",
  "name": "AiChatModels_config"
};

(node as any).hash = "dd7d00271a172d5dac0e84287d5ec9cb";

export default node;
