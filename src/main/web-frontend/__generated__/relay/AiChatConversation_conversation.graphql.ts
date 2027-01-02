/**
 * @generated SignedSource<<5d853a159cb0b16eb4f32acd1bd8f2bb>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type AiChatConversation_conversation$data = {
  readonly id: string;
  readonly lastUsedModel: {
    readonly " $fragmentSpreads": FragmentRefs<"AiChatModels_lastUsedModel">;
  } | null | undefined;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatMessageList_conversation">;
  readonly " $fragmentType": "AiChatConversation_conversation";
};
export type AiChatConversation_conversation$key = {
  readonly " $data"?: AiChatConversation_conversation$data;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatConversation_conversation">;
};

const node: ReaderFragment = {
  "argumentDefinitions": [],
  "kind": "Fragment",
  "metadata": null,
  "name": "AiChatConversation_conversation",
  "selections": [
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "id",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "concreteType": null,
      "kind": "LinkedField",
      "name": "lastUsedModel",
      "plural": false,
      "selections": [
        {
          "kind": "InlineDataFragmentSpread",
          "name": "AiChatModels_lastUsedModel",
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
          "args": null,
          "argumentDefinitions": []
        }
      ],
      "storageKey": null
    },
    {
      "args": null,
      "kind": "FragmentSpread",
      "name": "AiChatMessageList_conversation"
    }
  ],
  "type": "AiConversation",
  "abstractKey": null
};

(node as any).hash = "c655cd3d9436f0abd86bb3b8136fee49";

export default node;
