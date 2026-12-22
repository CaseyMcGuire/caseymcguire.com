/**
 * @generated SignedSource<<0199c9f302ba301b78b4e12255f1a7eb>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
export type AiMessageRole = "ASSISTANT" | "SYSTEM" | "TOOL" | "USER" | "%future added value";
export type ClaudeFable5_2Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeHaiku5_5Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeOpus5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeSonnet5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gemini4CarbonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type Gemini4NeonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type GeminiHeliumThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "MINIMAL" | "%future added value";
export type Gpt6_2SolReasoningEffort = "HIGH" | "LOW" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gpt6_3AstraReasoningEffort = "HIGH" | "LOW" | "MEDIUM" | "XHIGH" | "%future added value";
import { FragmentRefs } from "relay-runtime";
export type AiChatMessage_message$data = {
  readonly content: string;
  readonly model: {
    readonly __typename: "ClaudeFable5_2MessageModel";
    readonly claudeFable5_2Effort: ClaudeFable5_2Effort | null | undefined;
  } | {
    readonly __typename: "ClaudeHaiku5_5MessageModel";
    readonly claudeHaiku5_5Effort: ClaudeHaiku5_5Effort | null | undefined;
  } | {
    readonly __typename: "ClaudeOpus5_6MessageModel";
    readonly claudeOpus5_6Effort: ClaudeOpus5_6Effort | null | undefined;
  } | {
    readonly __typename: "ClaudeSonnet5_6MessageModel";
    readonly claudeSonnet5_6Effort: ClaudeSonnet5_6Effort | null | undefined;
  } | {
    readonly __typename: "Gemini4CarbonMessageModel";
    readonly gemini4CarbonEffort: Gemini4CarbonThinkingLevel | null | undefined;
  } | {
    readonly __typename: "Gemini4NeonMessageModel";
    readonly gemini4NeonEffort: Gemini4NeonThinkingLevel | null | undefined;
  } | {
    readonly __typename: "GeminiHeliumMessageModel";
    readonly geminiHeliumEffort: GeminiHeliumThinkingLevel | null | undefined;
  } | {
    readonly __typename: "Gpt6_2SolMessageModel";
    readonly gpt6_2SolEffort: Gpt6_2SolReasoningEffort | null | undefined;
  } | {
    readonly __typename: "Gpt6_3AstraMessageModel";
    readonly gpt6_3AstraEffort: Gpt6_3AstraReasoningEffort | null | undefined;
  } | {
    // This will never be '%other', but we need some
    // value in case none of the concrete values match.
    readonly __typename: "%other";
  } | null | undefined;
  readonly role: AiMessageRole;
  readonly " $fragmentType": "AiChatMessage_message";
};
export type AiChatMessage_message$key = {
  readonly " $data"?: AiChatMessage_message$data;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatMessage_message">;
};

const node: ReaderFragment = {
  "argumentDefinitions": [],
  "kind": "Fragment",
  "metadata": null,
  "name": "AiChatMessage_message",
  "selections": [
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "role",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "content",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "concreteType": null,
      "kind": "LinkedField",
      "name": "model",
      "plural": false,
      "selections": [
        {
          "alias": null,
          "args": null,
          "kind": "ScalarField",
          "name": "__typename",
          "storageKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "claudeFable5_2Effort",
              "args": null,
              "kind": "ScalarField",
              "name": "effort",
              "storageKey": null
            }
          ],
          "type": "ClaudeFable5_2MessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "claudeOpus5_6Effort",
              "args": null,
              "kind": "ScalarField",
              "name": "effort",
              "storageKey": null
            }
          ],
          "type": "ClaudeOpus5_6MessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "claudeSonnet5_6Effort",
              "args": null,
              "kind": "ScalarField",
              "name": "effort",
              "storageKey": null
            }
          ],
          "type": "ClaudeSonnet5_6MessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "claudeHaiku5_5Effort",
              "args": null,
              "kind": "ScalarField",
              "name": "effort",
              "storageKey": null
            }
          ],
          "type": "ClaudeHaiku5_5MessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "gpt6_2SolEffort",
              "args": null,
              "kind": "ScalarField",
              "name": "reasoningEffort",
              "storageKey": null
            }
          ],
          "type": "Gpt6_2SolMessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "gpt6_3AstraEffort",
              "args": null,
              "kind": "ScalarField",
              "name": "reasoningEffort",
              "storageKey": null
            }
          ],
          "type": "Gpt6_3AstraMessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "gemini4CarbonEffort",
              "args": null,
              "kind": "ScalarField",
              "name": "thinkingLevel",
              "storageKey": null
            }
          ],
          "type": "Gemini4CarbonMessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "gemini4NeonEffort",
              "args": null,
              "kind": "ScalarField",
              "name": "thinkingLevel",
              "storageKey": null
            }
          ],
          "type": "Gemini4NeonMessageModel",
          "abstractKey": null
        },
        {
          "kind": "InlineFragment",
          "selections": [
            {
              "alias": "geminiHeliumEffort",
              "args": null,
              "kind": "ScalarField",
              "name": "thinkingLevel",
              "storageKey": null
            }
          ],
          "type": "GeminiHeliumMessageModel",
          "abstractKey": null
        }
      ],
      "storageKey": null
    }
  ],
  "type": "AiMessage",
  "abstractKey": null
};

(node as any).hash = "4315d18d2b3256893c98f285528f0884";

export default node;
