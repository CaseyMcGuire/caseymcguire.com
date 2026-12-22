/**
 * @generated SignedSource<<c1c39e8564934d8e5046e17aa9dbfbb2>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type AiChatModel = "CLAUDE_FABLE_5_2" | "CLAUDE_HAIKU_5_5" | "CLAUDE_OPUS_5_6" | "CLAUDE_SONNET_5_6" | "GEMINI_4_CARBON" | "GEMINI_4_NEON" | "GEMINI_HELIUM" | "GPT_6_2_SOL" | "GPT_6_3_ASTRA" | "%future added value";
export type AiChatPageQuery$variables = {
  conversationId: string;
  hasConversation: boolean;
};
export type AiChatPageQuery$data = {
  readonly aiConversation?: {
    readonly id: string;
    readonly lastUsedModel: AiChatModel | null | undefined;
  } | null | undefined;
  readonly availableAiChatModels: ReadonlyArray<AiChatModel>;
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
  "name": "availableAiChatModels",
  "storageKey": null
},
v2 = [
  {
    "kind": "Variable",
    "name": "id",
    "variableName": "conversationId"
  }
],
v3 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v4 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "lastUsedModel",
  "storageKey": null
},
v5 = [
  {
    "kind": "Literal",
    "name": "first",
    "value": 50
  }
],
v6 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "__typename",
  "storageKey": null
},
v7 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "cursor",
  "storageKey": null
},
v8 = {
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
v9 = [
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
      (v1/*:: as any*/),
      {
        "condition": "hasConversation",
        "kind": "Condition",
        "passingValue": true,
        "selections": [
          {
            "alias": null,
            "args": (v2/*:: as any*/),
            "concreteType": "AiConversation",
            "kind": "LinkedField",
            "name": "aiConversation",
            "plural": false,
            "selections": [
              (v3/*:: as any*/),
              (v4/*:: as any*/)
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
      (v1/*:: as any*/),
      {
        "condition": "hasConversation",
        "kind": "Condition",
        "passingValue": true,
        "selections": [
          {
            "alias": null,
            "args": (v2/*:: as any*/),
            "concreteType": "AiConversation",
            "kind": "LinkedField",
            "name": "aiConversation",
            "plural": false,
            "selections": [
              (v3/*:: as any*/),
              (v4/*:: as any*/),
              {
                "alias": null,
                "args": (v5/*:: as any*/),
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
                          (v3/*:: as any*/),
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
                              (v6/*:: as any*/),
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
                          },
                          (v6/*:: as any*/)
                        ],
                        "storageKey": null
                      },
                      (v7/*:: as any*/)
                    ],
                    "storageKey": null
                  },
                  (v8/*:: as any*/)
                ],
                "storageKey": "messages(first:50)"
              },
              {
                "alias": null,
                "args": (v5/*:: as any*/),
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
        "args": (v9/*:: as any*/),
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
                  (v3/*:: as any*/),
                  {
                    "alias": null,
                    "args": null,
                    "kind": "ScalarField",
                    "name": "title",
                    "storageKey": null
                  },
                  (v6/*:: as any*/)
                ],
                "storageKey": null
              },
              (v7/*:: as any*/)
            ],
            "storageKey": null
          },
          (v8/*:: as any*/)
        ],
        "storageKey": "aiConversations(first:20)"
      },
      {
        "alias": null,
        "args": (v9/*:: as any*/),
        "filters": null,
        "handle": "connection",
        "key": "AiChatSidebar_aiConversations",
        "kind": "LinkedHandle",
        "name": "aiConversations"
      }
    ]
  },
  "params": {
    "cacheID": "21b97c128e16952c480b513330801fef",
    "id": null,
    "metadata": {},
    "name": "AiChatPageQuery",
    "operationKind": "query",
    "text": "query AiChatPageQuery(\n  $conversationId: ID!\n  $hasConversation: Boolean!\n) {\n  availableAiChatModels\n  aiConversation(id: $conversationId) @include(if: $hasConversation) {\n    id\n    lastUsedModel\n  }\n  ...AiChatMessageList_query_Q3aoS @include(if: $hasConversation)\n  ...AiChatSidebar_query\n}\n\nfragment AiChatMessageList_query_Q3aoS on Query {\n  aiConversation(id: $conversationId) {\n    id\n    messages(first: 50) {\n      edges {\n        node {\n          id\n          ...AiChatMessage_message\n          __typename\n        }\n        cursor\n      }\n      pageInfo {\n        endCursor\n        hasNextPage\n      }\n    }\n  }\n}\n\nfragment AiChatMessage_message on AiMessage {\n  role\n  content\n  model {\n    __typename\n    ... on ClaudeFable5_2MessageModel {\n      claudeFable5_2Effort: effort\n    }\n    ... on ClaudeOpus5_6MessageModel {\n      claudeOpus5_6Effort: effort\n    }\n    ... on ClaudeSonnet5_6MessageModel {\n      claudeSonnet5_6Effort: effort\n    }\n    ... on ClaudeHaiku5_5MessageModel {\n      claudeHaiku5_5Effort: effort\n    }\n    ... on Gpt6_2SolMessageModel {\n      gpt6_2SolEffort: reasoningEffort\n    }\n    ... on Gpt6_3AstraMessageModel {\n      gpt6_3AstraEffort: reasoningEffort\n    }\n    ... on Gemini4CarbonMessageModel {\n      gemini4CarbonEffort: thinkingLevel\n    }\n    ... on Gemini4NeonMessageModel {\n      gemini4NeonEffort: thinkingLevel\n    }\n    ... on GeminiHeliumMessageModel {\n      geminiHeliumEffort: thinkingLevel\n    }\n  }\n}\n\nfragment AiChatSidebar_query on Query {\n  aiConversations(first: 20) {\n    edges {\n      node {\n        id\n        title\n        __typename\n      }\n      cursor\n    }\n    pageInfo {\n      endCursor\n      hasNextPage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "828ce9713460f5a682cd51fc867849b4";

export default node;
