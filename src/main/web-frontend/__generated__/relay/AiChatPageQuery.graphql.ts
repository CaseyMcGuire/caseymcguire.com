/**
 * @generated SignedSource<<bf385fb649aef4431074747c2235885e>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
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
export type AiChatPageQuery$variables = {
  conversationId: string;
  hasConversation: boolean;
};
export type AiChatPageQuery$data = {
  readonly aiConversation?: {
    readonly id: string;
    readonly lastUsedModel: {
      readonly " $fragmentSpreads": FragmentRefs<"AiChatPage_lastUsedModel">;
    } | null | undefined;
  } | null | undefined;
  readonly availableAiChatModels: ReadonlyArray<{
    readonly __typename: "ClaudeFable5_2Option";
    readonly claudeFable5_2DefaultEffort: ClaudeFable5_2Effort;
    readonly claudeFable5_2Efforts: ReadonlyArray<{
      readonly label: string;
      readonly value: ClaudeFable5_2Effort;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "ClaudeHaiku5_5Option";
    readonly claudeHaiku5_5DefaultEffort: ClaudeHaiku5_5Effort;
    readonly claudeHaiku5_5Efforts: ReadonlyArray<{
      readonly label: string;
      readonly value: ClaudeHaiku5_5Effort;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "ClaudeOpus5_6Option";
    readonly claudeOpus5_6DefaultEffort: ClaudeOpus5_6Effort;
    readonly claudeOpus5_6Efforts: ReadonlyArray<{
      readonly label: string;
      readonly value: ClaudeOpus5_6Effort;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "ClaudeSonnet5_6Option";
    readonly claudeSonnet5_6DefaultEffort: ClaudeSonnet5_6Effort;
    readonly claudeSonnet5_6Efforts: ReadonlyArray<{
      readonly label: string;
      readonly value: ClaudeSonnet5_6Effort;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "Gemini4CarbonOption";
    readonly gemini4CarbonDefaultEffort: Gemini4CarbonThinkingLevel;
    readonly gemini4CarbonEfforts: ReadonlyArray<{
      readonly label: string;
      readonly value: Gemini4CarbonThinkingLevel;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "Gemini4NeonOption";
    readonly gemini4NeonDefaultEffort: Gemini4NeonThinkingLevel;
    readonly gemini4NeonEfforts: ReadonlyArray<{
      readonly label: string;
      readonly value: Gemini4NeonThinkingLevel;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "GeminiHeliumOption";
    readonly geminiHeliumDefaultEffort: GeminiHeliumThinkingLevel;
    readonly geminiHeliumEfforts: ReadonlyArray<{
      readonly label: string;
      readonly value: GeminiHeliumThinkingLevel;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "Gpt6_2SolOption";
    readonly gpt6_2SolDefaultEffort: Gpt6_2SolReasoningEffort;
    readonly gpt6_2SolEfforts: ReadonlyArray<{
      readonly label: string;
      readonly value: Gpt6_2SolReasoningEffort;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    readonly __typename: "Gpt6_3AstraOption";
    readonly gpt6_3AstraDefaultEffort: Gpt6_3AstraReasoningEffort;
    readonly gpt6_3AstraEfforts: ReadonlyArray<{
      readonly label: string;
      readonly value: Gpt6_3AstraReasoningEffort;
    }>;
    readonly label: string;
    readonly model: AiChatModel;
  } | {
    // This will never be '%other', but we need some
    // value in case none of the concrete values match.
    readonly __typename: "%other";
  }>;
  readonly messageList?: {
    readonly " $fragmentSpreads": FragmentRefs<"AiChatMessageList_query">;
  } | null | undefined;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatSidebar_query">;
};
export type AiChatPageQuery = {
  response: AiChatPageQuery$data;
  variables: AiChatPageQuery$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "conversationId"
  },
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "hasConversation"
  }
],
v1 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "__typename",
  "storageKey": null
},
v2 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "model",
  "storageKey": null
},
v3 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "label",
  "storageKey": null
},
v4 = [
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "value",
    "storageKey": null
  },
  (v3/*:: as any*/)
],
v5 = {
  "alias": null,
  "args": null,
  "concreteType": null,
  "kind": "LinkedField",
  "name": "availableAiChatModels",
  "plural": true,
  "selections": [
    (v1/*:: as any*/),
    {
      "kind": "InlineFragment",
      "selections": [
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "claudeFable5_2Efforts",
          "args": null,
          "concreteType": "ClaudeFable5_2EffortOption",
          "kind": "LinkedField",
          "name": "efforts",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "claudeOpus5_6Efforts",
          "args": null,
          "concreteType": "ClaudeOpus5_6EffortOption",
          "kind": "LinkedField",
          "name": "efforts",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "claudeSonnet5_6Efforts",
          "args": null,
          "concreteType": "ClaudeSonnet5_6EffortOption",
          "kind": "LinkedField",
          "name": "efforts",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "claudeHaiku5_5Efforts",
          "args": null,
          "concreteType": "ClaudeHaiku5_5EffortOption",
          "kind": "LinkedField",
          "name": "efforts",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "gpt6_2SolEfforts",
          "args": null,
          "concreteType": "Gpt6_2SolReasoningEffortOption",
          "kind": "LinkedField",
          "name": "reasoningEfforts",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "gpt6_3AstraEfforts",
          "args": null,
          "concreteType": "Gpt6_3AstraReasoningEffortOption",
          "kind": "LinkedField",
          "name": "reasoningEfforts",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "gemini4CarbonEfforts",
          "args": null,
          "concreteType": "Gemini4CarbonThinkingLevelOption",
          "kind": "LinkedField",
          "name": "thinkingLevels",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "gemini4NeonEfforts",
          "args": null,
          "concreteType": "Gemini4NeonThinkingLevelOption",
          "kind": "LinkedField",
          "name": "thinkingLevels",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
        (v2/*:: as any*/),
        (v3/*:: as any*/),
        {
          "alias": "geminiHeliumEfforts",
          "args": null,
          "concreteType": "GeminiHeliumThinkingLevelOption",
          "kind": "LinkedField",
          "name": "thinkingLevels",
          "plural": true,
          "selections": (v4/*:: as any*/),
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
  "storageKey": null
},
v6 = [
  {
    "kind": "Variable",
    "name": "id",
    "variableName": "conversationId"
  }
],
v7 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v8 = {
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
v9 = {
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
v10 = {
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
v11 = {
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
v12 = {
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
v13 = {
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
v14 = {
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
v15 = {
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
v16 = {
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
},
v17 = [
  {
    "kind": "Literal",
    "name": "first",
    "value": 50
  }
],
v18 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "cursor",
  "storageKey": null
},
v19 = {
  "alias": null,
  "args": null,
  "concreteType": "PageInfo",
  "kind": "LinkedField",
  "name": "pageInfo",
  "plural": false,
  "selections": [
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "endCursor",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "hasNextPage",
      "storageKey": null
    }
  ],
  "storageKey": null
},
v20 = [
  {
    "kind": "Literal",
    "name": "first",
    "value": 20
  }
];
return {
  "fragment": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Fragment",
    "metadata": null,
    "name": "AiChatPageQuery",
    "selections": [
      (v5/*:: as any*/),
      {
        "condition": "hasConversation",
        "kind": "Condition",
        "passingValue": true,
        "selections": [
          {
            "alias": null,
            "args": (v6/*:: as any*/),
            "concreteType": "AiConversation",
            "kind": "LinkedField",
            "name": "aiConversation",
            "plural": false,
            "selections": [
              (v7/*:: as any*/),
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
                    "name": "AiChatPage_lastUsedModel",
                    "selections": [
                      (v1/*:: as any*/),
                      (v8/*:: as any*/),
                      (v9/*:: as any*/),
                      (v10/*:: as any*/),
                      (v11/*:: as any*/),
                      (v12/*:: as any*/),
                      (v13/*:: as any*/),
                      (v14/*:: as any*/),
                      (v15/*:: as any*/),
                      (v16/*:: as any*/)
                    ],
                    "args": null,
                    "argumentDefinitions": []
                  }
                ],
                "storageKey": null
              }
            ],
            "storageKey": null
          },
          {
            "fragment": {
              "kind": "InlineFragment",
              "selections": [
                {
                  "args": [
                    {
                      "kind": "Variable",
                      "name": "conversationId",
                      "variableName": "conversationId"
                    }
                  ],
                  "kind": "FragmentSpread",
                  "name": "AiChatMessageList_query"
                }
              ],
              "type": "Query",
              "abstractKey": null
            },
            "kind": "AliasedInlineFragmentSpread",
            "name": "messageList"
          }
        ]
      },
      {
        "args": null,
        "kind": "FragmentSpread",
        "name": "AiChatSidebar_query"
      }
    ],
    "type": "Query",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "AiChatPageQuery",
    "selections": [
      (v5/*:: as any*/),
      {
        "condition": "hasConversation",
        "kind": "Condition",
        "passingValue": true,
        "selections": [
          {
            "alias": null,
            "args": (v6/*:: as any*/),
            "concreteType": "AiConversation",
            "kind": "LinkedField",
            "name": "aiConversation",
            "plural": false,
            "selections": [
              (v7/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": null,
                "kind": "LinkedField",
                "name": "lastUsedModel",
                "plural": false,
                "selections": [
                  (v1/*:: as any*/),
                  {
                    "kind": "TypeDiscriminator",
                    "abstractKey": "__isAiMessageModel"
                  },
                  (v8/*:: as any*/),
                  (v9/*:: as any*/),
                  (v10/*:: as any*/),
                  (v11/*:: as any*/),
                  (v12/*:: as any*/),
                  (v13/*:: as any*/),
                  (v14/*:: as any*/),
                  (v15/*:: as any*/),
                  (v16/*:: as any*/)
                ],
                "storageKey": null
              },
              {
                "alias": null,
                "args": (v17/*:: as any*/),
                "concreteType": "AiMessageConnection",
                "kind": "LinkedField",
                "name": "messages",
                "plural": false,
                "selections": [
                  {
                    "alias": null,
                    "args": null,
                    "concreteType": "AiMessageEdge",
                    "kind": "LinkedField",
                    "name": "edges",
                    "plural": true,
                    "selections": [
                      {
                        "alias": null,
                        "args": null,
                        "concreteType": "AiMessage",
                        "kind": "LinkedField",
                        "name": "node",
                        "plural": false,
                        "selections": [
                          (v7/*:: as any*/),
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
                            "kind": "ScalarField",
                            "name": "thinkingSummary",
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
                              (v1/*:: as any*/),
                              (v3/*:: as any*/),
                              {
                                "alias": null,
                                "args": null,
                                "kind": "ScalarField",
                                "name": "effortLabel",
                                "storageKey": null
                              }
                            ],
                            "storageKey": null
                          },
                          (v1/*:: as any*/)
                        ],
                        "storageKey": null
                      },
                      (v18/*:: as any*/)
                    ],
                    "storageKey": null
                  },
                  (v19/*:: as any*/)
                ],
                "storageKey": "messages(first:50)"
              },
              {
                "alias": null,
                "args": (v17/*:: as any*/),
                "filters": null,
                "handle": "connection",
                "key": "AiChatMessageList_messages",
                "kind": "LinkedHandle",
                "name": "messages"
              }
            ],
            "storageKey": null
          }
        ]
      },
      {
        "alias": null,
        "args": (v20/*:: as any*/),
        "concreteType": "AiConversationConnection",
        "kind": "LinkedField",
        "name": "aiConversations",
        "plural": false,
        "selections": [
          {
            "alias": null,
            "args": null,
            "concreteType": "AiConversationEdge",
            "kind": "LinkedField",
            "name": "edges",
            "plural": true,
            "selections": [
              {
                "alias": null,
                "args": null,
                "concreteType": "AiConversation",
                "kind": "LinkedField",
                "name": "node",
                "plural": false,
                "selections": [
                  (v7/*:: as any*/),
                  {
                    "alias": null,
                    "args": null,
                    "kind": "ScalarField",
                    "name": "title",
                    "storageKey": null
                  },
                  (v1/*:: as any*/)
                ],
                "storageKey": null
              },
              (v18/*:: as any*/)
            ],
            "storageKey": null
          },
          (v19/*:: as any*/)
        ],
        "storageKey": "aiConversations(first:20)"
      },
      {
        "alias": null,
        "args": (v20/*:: as any*/),
        "filters": null,
        "handle": "connection",
        "key": "AiChatSidebar_aiConversations",
        "kind": "LinkedHandle",
        "name": "aiConversations"
      }
    ]
  },
  "params": {
    "cacheID": "8e4927b4cd79aa3f4763058a73f0b92a",
    "id": null,
    "metadata": {},
    "name": "AiChatPageQuery",
    "operationKind": "query",
    "text": "query AiChatPageQuery(\n  $conversationId: ID!\n  $hasConversation: Boolean!\n) {\n  availableAiChatModels {\n    __typename\n    ... on ClaudeFable5_2Option {\n      model\n      label\n      claudeFable5_2Efforts: efforts {\n        value\n        label\n      }\n      claudeFable5_2DefaultEffort: defaultEffort\n    }\n    ... on ClaudeOpus5_6Option {\n      model\n      label\n      claudeOpus5_6Efforts: efforts {\n        value\n        label\n      }\n      claudeOpus5_6DefaultEffort: defaultEffort\n    }\n    ... on ClaudeSonnet5_6Option {\n      model\n      label\n      claudeSonnet5_6Efforts: efforts {\n        value\n        label\n      }\n      claudeSonnet5_6DefaultEffort: defaultEffort\n    }\n    ... on ClaudeHaiku5_5Option {\n      model\n      label\n      claudeHaiku5_5Efforts: efforts {\n        value\n        label\n      }\n      claudeHaiku5_5DefaultEffort: defaultEffort\n    }\n    ... on Gpt6_2SolOption {\n      model\n      label\n      gpt6_2SolEfforts: reasoningEfforts {\n        value\n        label\n      }\n      gpt6_2SolDefaultEffort: defaultReasoningEffort\n    }\n    ... on Gpt6_3AstraOption {\n      model\n      label\n      gpt6_3AstraEfforts: reasoningEfforts {\n        value\n        label\n      }\n      gpt6_3AstraDefaultEffort: defaultReasoningEffort\n    }\n    ... on Gemini4CarbonOption {\n      model\n      label\n      gemini4CarbonEfforts: thinkingLevels {\n        value\n        label\n      }\n      gemini4CarbonDefaultEffort: defaultThinkingLevel\n    }\n    ... on Gemini4NeonOption {\n      model\n      label\n      gemini4NeonEfforts: thinkingLevels {\n        value\n        label\n      }\n      gemini4NeonDefaultEffort: defaultThinkingLevel\n    }\n    ... on GeminiHeliumOption {\n      model\n      label\n      geminiHeliumEfforts: thinkingLevels {\n        value\n        label\n      }\n      geminiHeliumDefaultEffort: defaultThinkingLevel\n    }\n  }\n  aiConversation(id: $conversationId) @include(if: $hasConversation) {\n    id\n    lastUsedModel {\n      __typename\n      ...AiChatPage_lastUsedModel\n    }\n  }\n  ...AiChatMessageList_query_Q3aoS @include(if: $hasConversation)\n  ...AiChatSidebar_query\n}\n\nfragment AiChatMessageList_query_Q3aoS on Query {\n  aiConversation(id: $conversationId) {\n    id\n    messages(first: 50) {\n      edges {\n        node {\n          id\n          ...AiChatMessage_message\n          __typename\n        }\n        cursor\n      }\n      pageInfo {\n        endCursor\n        hasNextPage\n      }\n    }\n  }\n}\n\nfragment AiChatMessage_message on AiMessage {\n  role\n  content\n  thinkingSummary\n  model {\n    __typename\n    label\n    effortLabel\n  }\n}\n\nfragment AiChatPage_lastUsedModel on AiMessageModel {\n  __isAiMessageModel: __typename\n  __typename\n  ... on ClaudeFable5_2MessageModel {\n    claudeFable5_2Effort: effort\n  }\n  ... on ClaudeOpus5_6MessageModel {\n    claudeOpus5_6Effort: effort\n  }\n  ... on ClaudeSonnet5_6MessageModel {\n    claudeSonnet5_6Effort: effort\n  }\n  ... on ClaudeHaiku5_5MessageModel {\n    claudeHaiku5_5Effort: effort\n  }\n  ... on Gpt6_2SolMessageModel {\n    gpt6_2SolEffort: reasoningEffort\n  }\n  ... on Gpt6_3AstraMessageModel {\n    gpt6_3AstraEffort: reasoningEffort\n  }\n  ... on Gemini4CarbonMessageModel {\n    gemini4CarbonEffort: thinkingLevel\n  }\n  ... on Gemini4NeonMessageModel {\n    gemini4NeonEffort: thinkingLevel\n  }\n  ... on GeminiHeliumMessageModel {\n    geminiHeliumEffort: thinkingLevel\n  }\n}\n\nfragment AiChatSidebar_query on Query {\n  aiConversations(first: 20) {\n    edges {\n      node {\n        id\n        title\n        __typename\n      }\n      cursor\n    }\n    pageInfo {\n      endCursor\n      hasNextPage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "baa3df288cf7f0a4989991d7ab6b1962";

export default node;
