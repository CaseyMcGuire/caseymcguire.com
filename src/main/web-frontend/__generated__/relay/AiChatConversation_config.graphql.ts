/**
 * @generated SignedSource<<fd77a56e77804be6909eab7b0bedfc2c>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type AiChatConversation_config$data = {
  readonly " $fragmentSpreads": FragmentRefs<"AiChatModelPicker_config" | "AiChatModels_config">;
  readonly " $fragmentType": "AiChatConversation_config";
};
export type AiChatConversation_config$key = {
  readonly " $data"?: AiChatConversation_config$data;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatConversation_config">;
};

const node: ReaderFragment = (function(){
var v0 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "model",
  "storageKey": null
},
v1 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "label",
  "storageKey": null
},
v2 = [
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "value",
    "storageKey": null
  },
  (v1/*:: as any*/)
];
return {
  "argumentDefinitions": [],
  "kind": "Fragment",
  "metadata": null,
  "name": "AiChatConversation_config",
  "selections": [
    {
      "kind": "InlineDataFragmentSpread",
      "name": "AiChatModels_config",
      "selections": [
        {
          "alias": null,
          "args": null,
          "kind": "ScalarField",
          "name": "defaultModel",
          "storageKey": null
        },
        {
          "alias": null,
          "args": null,
          "concreteType": "AiChatModelGroup",
          "kind": "LinkedField",
          "name": "modelGroups",
          "plural": true,
          "selections": [
            {
              "alias": null,
              "args": null,
              "kind": "ScalarField",
              "name": "provider",
              "storageKey": null
            },
            {
              "alias": null,
              "args": null,
              "concreteType": null,
              "kind": "LinkedField",
              "name": "models",
              "plural": true,
              "selections": [
                (v0/*:: as any*/),
                {
                  "kind": "InlineDataFragmentSpread",
                  "name": "AiChatModels_option",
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
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "claudeFable5_2Efforts",
                          "args": null,
                          "concreteType": "ClaudeFable5_2EffortOption",
                          "kind": "LinkedField",
                          "name": "efforts",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "claudeFable5_2DefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultEffort",
                          "storageKey": null
                        }
                      ],
                      "type": "ClaudeFable5_2Option",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "claudeOpus5_6Efforts",
                          "args": null,
                          "concreteType": "ClaudeOpus5_6EffortOption",
                          "kind": "LinkedField",
                          "name": "efforts",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "claudeOpus5_6DefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultEffort",
                          "storageKey": null
                        }
                      ],
                      "type": "ClaudeOpus5_6Option",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "claudeSonnet5_6Efforts",
                          "args": null,
                          "concreteType": "ClaudeSonnet5_6EffortOption",
                          "kind": "LinkedField",
                          "name": "efforts",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "claudeSonnet5_6DefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultEffort",
                          "storageKey": null
                        }
                      ],
                      "type": "ClaudeSonnet5_6Option",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "claudeHaiku5_5Efforts",
                          "args": null,
                          "concreteType": "ClaudeHaiku5_5EffortOption",
                          "kind": "LinkedField",
                          "name": "efforts",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "claudeHaiku5_5DefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultEffort",
                          "storageKey": null
                        }
                      ],
                      "type": "ClaudeHaiku5_5Option",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "gpt6_2SolEfforts",
                          "args": null,
                          "concreteType": "Gpt6_2SolReasoningEffortOption",
                          "kind": "LinkedField",
                          "name": "reasoningEfforts",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "gpt6_2SolDefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultReasoningEffort",
                          "storageKey": null
                        }
                      ],
                      "type": "Gpt6_2SolOption",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "gpt6_3AstraEfforts",
                          "args": null,
                          "concreteType": "Gpt6_3AstraReasoningEffortOption",
                          "kind": "LinkedField",
                          "name": "reasoningEfforts",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "gpt6_3AstraDefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultReasoningEffort",
                          "storageKey": null
                        }
                      ],
                      "type": "Gpt6_3AstraOption",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "gemini4CarbonEfforts",
                          "args": null,
                          "concreteType": "Gemini4CarbonThinkingLevelOption",
                          "kind": "LinkedField",
                          "name": "thinkingLevels",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "gemini4CarbonDefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultThinkingLevel",
                          "storageKey": null
                        }
                      ],
                      "type": "Gemini4CarbonOption",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "gemini4NeonEfforts",
                          "args": null,
                          "concreteType": "Gemini4NeonThinkingLevelOption",
                          "kind": "LinkedField",
                          "name": "thinkingLevels",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "gemini4NeonDefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultThinkingLevel",
                          "storageKey": null
                        }
                      ],
                      "type": "Gemini4NeonOption",
                      "abstractKey": null
                    },
                    {
                      "kind": "InlineFragment",
                      "selections": [
                        (v0/*:: as any*/),
                        (v1/*:: as any*/),
                        {
                          "alias": "geminiHeliumEfforts",
                          "args": null,
                          "concreteType": "GeminiHeliumThinkingLevelOption",
                          "kind": "LinkedField",
                          "name": "thinkingLevels",
                          "plural": true,
                          "selections": (v2/*:: as any*/),
                          "storageKey": null
                        },
                        {
                          "alias": "geminiHeliumDefaultEffort",
                          "args": null,
                          "kind": "ScalarField",
                          "name": "defaultThinkingLevel",
                          "storageKey": null
                        }
                      ],
                      "type": "GeminiHeliumOption",
                      "abstractKey": null
                    }
                  ],
                  "args": null,
                  "argumentDefinitions": []
                }
              ],
              "storageKey": null
            }
          ],
          "storageKey": null
        }
      ],
      "args": null,
      "argumentDefinitions": []
    },
    {
      "args": null,
      "kind": "FragmentSpread",
      "name": "AiChatModelPicker_config"
    }
  ],
  "type": "AiChatConfig",
  "abstractKey": null
};
})();

(node as any).hash = "9a040f8fb2966ca167143fb528e72829";

export default node;
