/**
 * @generated SignedSource<<f111e9c2a4f6cf880197f8e88c73c5d0>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type LibraryDocumentChatPanelQuery$variables = {
  documentId: string;
};
export type LibraryDocumentChatPanelQuery$data = {
  readonly aiChatConfig: {
    readonly " $fragmentSpreads": FragmentRefs<"AiChatConversation_config">;
  };
  readonly document: {
    readonly " $fragmentSpreads": FragmentRefs<"LibraryDocumentChatPanelView_response">;
  };
};
export type LibraryDocumentChatPanelQuery = {
  response: LibraryDocumentChatPanelQuery$data;
  variables: LibraryDocumentChatPanelQuery$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "documentId"
  }
],
v1 = [
  {
    "kind": "Variable",
    "name": "id",
    "variableName": "documentId"
  }
],
v2 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "__typename",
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
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v6 = [
  {
    "kind": "Literal",
    "name": "first",
    "value": 50
  }
];
return {
  "fragment": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Fragment",
    "metadata": null,
    "name": "LibraryDocumentChatPanelQuery",
    "selections": [
      {
        "alias": null,
        "args": null,
        "concreteType": "AiChatConfig",
        "kind": "LinkedField",
        "name": "aiChatConfig",
        "plural": false,
        "selections": [
          {
            "args": null,
            "kind": "FragmentSpread",
            "name": "AiChatConversation_config"
          }
        ],
        "storageKey": null
      },
      {
        "alias": null,
        "args": (v1/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "document",
        "plural": false,
        "selections": [
          {
            "args": null,
            "kind": "FragmentSpread",
            "name": "LibraryDocumentChatPanelView_response"
          }
        ],
        "storageKey": null
      }
    ],
    "type": "Query",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "LibraryDocumentChatPanelQuery",
    "selections": [
      {
        "alias": null,
        "args": null,
        "concreteType": "AiChatConfig",
        "kind": "LinkedField",
        "name": "aiChatConfig",
        "plural": false,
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
                  (v2/*:: as any*/),
                  {
                    "alias": null,
                    "args": null,
                    "kind": "ScalarField",
                    "name": "model",
                    "storageKey": null
                  },
                  {
                    "kind": "TypeDiscriminator",
                    "abstractKey": "__isAiChatModelOption"
                  },
                  {
                    "kind": "InlineFragment",
                    "selections": [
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
              (v3/*:: as any*/)
            ],
            "storageKey": null
          }
        ],
        "storageKey": null
      },
      {
        "alias": null,
        "args": (v1/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "document",
        "plural": false,
        "selections": [
          (v2/*:: as any*/),
          {
            "kind": "TypeDiscriminator",
            "abstractKey": "__isDocumentResponse"
          },
          {
            "kind": "InlineFragment",
            "selections": [
              {
                "alias": null,
                "args": null,
                "concreteType": "Document",
                "kind": "LinkedField",
                "name": "document",
                "plural": false,
                "selections": [
                  (v5/*:: as any*/),
                  {
                    "alias": "latestAiConversations",
                    "args": [
                      {
                        "kind": "Literal",
                        "name": "first",
                        "value": 1
                      }
                    ],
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
                              (v5/*:: as any*/),
                              {
                                "alias": null,
                                "args": null,
                                "concreteType": null,
                                "kind": "LinkedField",
                                "name": "lastUsedModel",
                                "plural": false,
                                "selections": [
                                  (v2/*:: as any*/),
                                  {
                                    "kind": "TypeDiscriminator",
                                    "abstractKey": "__isAiMessageModel"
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
                              },
                              {
                                "alias": null,
                                "args": (v6/*:: as any*/),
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
                                          (v5/*:: as any*/),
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
                                              (v2/*:: as any*/),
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
                                          (v2/*:: as any*/)
                                        ],
                                        "storageKey": null
                                      },
                                      {
                                        "alias": null,
                                        "args": null,
                                        "kind": "ScalarField",
                                        "name": "cursor",
                                        "storageKey": null
                                      }
                                    ],
                                    "storageKey": null
                                  },
                                  {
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
                                  }
                                ],
                                "storageKey": "messages(first:50)"
                              },
                              {
                                "alias": null,
                                "args": (v6/*:: as any*/),
                                "filters": null,
                                "handle": "connection",
                                "key": "AiChatMessageList_messages",
                                "kind": "LinkedHandle",
                                "name": "messages"
                              }
                            ],
                            "storageKey": null
                          }
                        ],
                        "storageKey": null
                      }
                    ],
                    "storageKey": "aiConversations(first:1)"
                  }
                ],
                "storageKey": null
              }
            ],
            "type": "SuccessfulDocumentResponse",
            "abstractKey": null
          },
          {
            "kind": "InlineFragment",
            "selections": [
              {
                "alias": null,
                "args": null,
                "kind": "ScalarField",
                "name": "userFacingErrorMessage",
                "storageKey": null
              }
            ],
            "type": "DocumentNotFoundResponse",
            "abstractKey": null
          }
        ],
        "storageKey": null
      }
    ]
  },
  "params": {
    "cacheID": "e2af31922039732b059014a1e7b99b9d",
    "id": null,
    "metadata": {},
    "name": "LibraryDocumentChatPanelQuery",
    "operationKind": "query",
    "text": "query LibraryDocumentChatPanelQuery(\n  $documentId: ID!\n) {\n  aiChatConfig {\n    ...AiChatConversation_config\n  }\n  document(id: $documentId) {\n    __typename\n    ...LibraryDocumentChatPanelView_response\n  }\n}\n\nfragment AiChatConversation_config on AiChatConfig {\n  ...AiChatModels_config\n  ...AiChatModelPicker_config\n}\n\nfragment AiChatConversation_conversation on AiConversation {\n  id\n  lastUsedModel {\n    __typename\n    ...AiChatModels_lastUsedModel\n  }\n  ...AiChatMessageList_conversation\n}\n\nfragment AiChatMessageList_conversation on AiConversation {\n  messages(first: 50) {\n    edges {\n      node {\n        id\n        ...AiChatMessage_message\n        __typename\n      }\n      cursor\n    }\n    pageInfo {\n      endCursor\n      hasNextPage\n    }\n  }\n}\n\nfragment AiChatMessage_message on AiMessage {\n  role\n  content\n  thinkingSummary\n  model {\n    __typename\n    label\n    effortLabel\n  }\n}\n\nfragment AiChatModelPicker_config on AiChatConfig {\n  modelGroups {\n    provider\n    label\n    models {\n      __typename\n      ...AiChatModels_option\n    }\n  }\n}\n\nfragment AiChatModels_config on AiChatConfig {\n  defaultModel\n  modelGroups {\n    provider\n    models {\n      __typename\n      model\n      ...AiChatModels_option\n    }\n  }\n}\n\nfragment AiChatModels_lastUsedModel on AiMessageModel {\n  __isAiMessageModel: __typename\n  __typename\n  ... on ClaudeFable5_2MessageModel {\n    claudeFable5_2Effort: effort\n  }\n  ... on ClaudeOpus5_6MessageModel {\n    claudeOpus5_6Effort: effort\n  }\n  ... on ClaudeSonnet5_6MessageModel {\n    claudeSonnet5_6Effort: effort\n  }\n  ... on ClaudeHaiku5_5MessageModel {\n    claudeHaiku5_5Effort: effort\n  }\n  ... on Gpt6_2SolMessageModel {\n    gpt6_2SolEffort: reasoningEffort\n  }\n  ... on Gpt6_3AstraMessageModel {\n    gpt6_3AstraEffort: reasoningEffort\n  }\n  ... on Gemini4CarbonMessageModel {\n    gemini4CarbonEffort: thinkingLevel\n  }\n  ... on Gemini4NeonMessageModel {\n    gemini4NeonEffort: thinkingLevel\n  }\n  ... on GeminiHeliumMessageModel {\n    geminiHeliumEffort: thinkingLevel\n  }\n}\n\nfragment AiChatModels_option on AiChatModelOption {\n  __isAiChatModelOption: __typename\n  __typename\n  ... on ClaudeFable5_2Option {\n    model\n    label\n    claudeFable5_2Efforts: efforts {\n      value\n      label\n    }\n    claudeFable5_2DefaultEffort: defaultEffort\n  }\n  ... on ClaudeOpus5_6Option {\n    model\n    label\n    claudeOpus5_6Efforts: efforts {\n      value\n      label\n    }\n    claudeOpus5_6DefaultEffort: defaultEffort\n  }\n  ... on ClaudeSonnet5_6Option {\n    model\n    label\n    claudeSonnet5_6Efforts: efforts {\n      value\n      label\n    }\n    claudeSonnet5_6DefaultEffort: defaultEffort\n  }\n  ... on ClaudeHaiku5_5Option {\n    model\n    label\n    claudeHaiku5_5Efforts: efforts {\n      value\n      label\n    }\n    claudeHaiku5_5DefaultEffort: defaultEffort\n  }\n  ... on Gpt6_2SolOption {\n    model\n    label\n    gpt6_2SolEfforts: reasoningEfforts {\n      value\n      label\n    }\n    gpt6_2SolDefaultEffort: defaultReasoningEffort\n  }\n  ... on Gpt6_3AstraOption {\n    model\n    label\n    gpt6_3AstraEfforts: reasoningEfforts {\n      value\n      label\n    }\n    gpt6_3AstraDefaultEffort: defaultReasoningEffort\n  }\n  ... on Gemini4CarbonOption {\n    model\n    label\n    gemini4CarbonEfforts: thinkingLevels {\n      value\n      label\n    }\n    gemini4CarbonDefaultEffort: defaultThinkingLevel\n  }\n  ... on Gemini4NeonOption {\n    model\n    label\n    gemini4NeonEfforts: thinkingLevels {\n      value\n      label\n    }\n    gemini4NeonDefaultEffort: defaultThinkingLevel\n  }\n  ... on GeminiHeliumOption {\n    model\n    label\n    geminiHeliumEfforts: thinkingLevels {\n      value\n      label\n    }\n    geminiHeliumDefaultEffort: defaultThinkingLevel\n  }\n}\n\nfragment LibraryDocumentChatPanelView_response on DocumentResponse {\n  __isDocumentResponse: __typename\n  __typename\n  ... on SuccessfulDocumentResponse {\n    document {\n      id\n      latestAiConversations: aiConversations(first: 1) {\n        edges {\n          node {\n            id\n            ...AiChatConversation_conversation\n          }\n        }\n      }\n    }\n  }\n  ... on DocumentNotFoundResponse {\n    userFacingErrorMessage\n  }\n}\n"
  }
};
})();

(node as any).hash = "a7248d16bf17c5a8f3f262ab0e71c87f";

export default node;
