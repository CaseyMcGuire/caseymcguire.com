/**
 * @generated SignedSource<<6c557b31f6448aa61cfe9314014b5d94>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type LibraryDocumentSavedChatQuery$variables = {
  conversationId: string;
};
export type LibraryDocumentSavedChatQuery$data = {
  readonly aiConversation: {
    readonly " $fragmentSpreads": FragmentRefs<"AiChatConversation_conversation">;
  } | null | undefined;
};
export type LibraryDocumentSavedChatQuery = {
  response: LibraryDocumentSavedChatQuery$data;
  variables: LibraryDocumentSavedChatQuery$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "conversationId"
  }
],
v1 = [
  {
    "kind": "Variable",
    "name": "id",
    "variableName": "conversationId"
  }
],
v2 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v3 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "__typename",
  "storageKey": null
},
v4 = [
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
    "name": "LibraryDocumentSavedChatQuery",
    "selections": [
      {
        "alias": null,
        "args": (v1/*:: as any*/),
        "concreteType": "AiConversation",
        "kind": "LinkedField",
        "name": "aiConversation",
        "plural": false,
        "selections": [
          {
            "args": null,
            "kind": "FragmentSpread",
            "name": "AiChatConversation_conversation"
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
    "name": "LibraryDocumentSavedChatQuery",
    "selections": [
      {
        "alias": null,
        "args": (v1/*:: as any*/),
        "concreteType": "AiConversation",
        "kind": "LinkedField",
        "name": "aiConversation",
        "plural": false,
        "selections": [
          (v2/*:: as any*/),
          {
            "alias": null,
            "args": null,
            "concreteType": null,
            "kind": "LinkedField",
            "name": "lastUsedModel",
            "plural": false,
            "selections": [
              (v3/*:: as any*/),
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
            "args": (v4/*:: as any*/),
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
                      (v2/*:: as any*/),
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
                          (v3/*:: as any*/),
                          {
                            "alias": null,
                            "args": null,
                            "kind": "ScalarField",
                            "name": "label",
                            "storageKey": null
                          },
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
                      (v3/*:: as any*/)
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
            "args": (v4/*:: as any*/),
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
  "params": {
    "cacheID": "8a30746086720a3d01445fdead2e79aa",
    "id": null,
    "metadata": {},
    "name": "LibraryDocumentSavedChatQuery",
    "operationKind": "query",
    "text": "query LibraryDocumentSavedChatQuery(\n  $conversationId: ID!\n) {\n  aiConversation(id: $conversationId) {\n    ...AiChatConversation_conversation\n    id\n  }\n}\n\nfragment AiChatConversation_conversation on AiConversation {\n  id\n  lastUsedModel {\n    __typename\n    ...AiChatModels_lastUsedModel\n  }\n  ...AiChatMessageList_conversation\n}\n\nfragment AiChatMessageList_conversation on AiConversation {\n  messages(first: 50) {\n    edges {\n      node {\n        id\n        ...AiChatMessage_message\n        __typename\n      }\n      cursor\n    }\n    pageInfo {\n      endCursor\n      hasNextPage\n    }\n  }\n}\n\nfragment AiChatMessage_message on AiMessage {\n  role\n  content\n  thinkingSummary\n  model {\n    __typename\n    label\n    effortLabel\n  }\n}\n\nfragment AiChatModels_lastUsedModel on AiMessageModel {\n  __isAiMessageModel: __typename\n  __typename\n  ... on ClaudeFable5_2MessageModel {\n    claudeFable5_2Effort: effort\n  }\n  ... on ClaudeOpus5_6MessageModel {\n    claudeOpus5_6Effort: effort\n  }\n  ... on ClaudeSonnet5_6MessageModel {\n    claudeSonnet5_6Effort: effort\n  }\n  ... on ClaudeHaiku5_5MessageModel {\n    claudeHaiku5_5Effort: effort\n  }\n  ... on Gpt6_2SolMessageModel {\n    gpt6_2SolEffort: reasoningEffort\n  }\n  ... on Gpt6_3AstraMessageModel {\n    gpt6_3AstraEffort: reasoningEffort\n  }\n  ... on Gemini4CarbonMessageModel {\n    gemini4CarbonEffort: thinkingLevel\n  }\n  ... on Gemini4NeonMessageModel {\n    gemini4NeonEffort: thinkingLevel\n  }\n  ... on GeminiHeliumMessageModel {\n    geminiHeliumEffort: thinkingLevel\n  }\n}\n"
  }
};
})();

(node as any).hash = "839f8797f83660afe008880ae751434a";

export default node;
