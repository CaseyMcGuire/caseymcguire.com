/**
 * @generated SignedSource<<02d6f8354f9212e8dd2d47e31d5ea9a0>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type ChatErrorCode = "CONVERSATION_NOT_FOUND" | "DOCUMENTS_CANNOT_CHANGE" | "DOCUMENT_NOT_FOUND" | "MODEL_NOT_AVAILABLE" | "NOT_LOGGED_IN" | "TOO_MANY_DOCUMENTS" | "UNKNOWN" | "%future added value";
export type ClaudeFable5_2Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeHaiku5_5Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeOpus5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeSonnet5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gemini4CarbonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type Gemini4NeonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type GeminiHeliumThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "MINIMAL" | "%future added value";
export type Gpt6_2SolReasoningEffort = "HIGH" | "LOW" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gpt6_3AstraReasoningEffort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type AiChatModelInput = {
  claudeFable5_2: ClaudeFable5_2Input;
  claudeHaiku5_5?: never;
  claudeOpus5_6?: never;
  claudeSonnet5_6?: never;
  gemini4Carbon?: never;
  gemini4Neon?: never;
  geminiHelium?: never;
  gpt6_2Sol?: never;
  gpt6_3Astra?: never;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5?: never;
  claudeOpus5_6: ClaudeOpus5_6Input;
  claudeSonnet5_6?: never;
  gemini4Carbon?: never;
  gemini4Neon?: never;
  geminiHelium?: never;
  gpt6_2Sol?: never;
  gpt6_3Astra?: never;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5?: never;
  claudeOpus5_6?: never;
  claudeSonnet5_6: ClaudeSonnet5_6Input;
  gemini4Carbon?: never;
  gemini4Neon?: never;
  geminiHelium?: never;
  gpt6_2Sol?: never;
  gpt6_3Astra?: never;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5: ClaudeHaiku5_5Input;
  claudeOpus5_6?: never;
  claudeSonnet5_6?: never;
  gemini4Carbon?: never;
  gemini4Neon?: never;
  geminiHelium?: never;
  gpt6_2Sol?: never;
  gpt6_3Astra?: never;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5?: never;
  claudeOpus5_6?: never;
  claudeSonnet5_6?: never;
  gemini4Carbon?: never;
  gemini4Neon?: never;
  geminiHelium?: never;
  gpt6_2Sol: Gpt6_2SolInput;
  gpt6_3Astra?: never;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5?: never;
  claudeOpus5_6?: never;
  claudeSonnet5_6?: never;
  gemini4Carbon?: never;
  gemini4Neon?: never;
  geminiHelium?: never;
  gpt6_2Sol?: never;
  gpt6_3Astra: Gpt6_3AstraInput;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5?: never;
  claudeOpus5_6?: never;
  claudeSonnet5_6?: never;
  gemini4Carbon: Gemini4CarbonInput;
  gemini4Neon?: never;
  geminiHelium?: never;
  gpt6_2Sol?: never;
  gpt6_3Astra?: never;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5?: never;
  claudeOpus5_6?: never;
  claudeSonnet5_6?: never;
  gemini4Carbon?: never;
  gemini4Neon: Gemini4NeonInput;
  geminiHelium?: never;
  gpt6_2Sol?: never;
  gpt6_3Astra?: never;
} | {
  claudeFable5_2?: never;
  claudeHaiku5_5?: never;
  claudeOpus5_6?: never;
  claudeSonnet5_6?: never;
  gemini4Carbon?: never;
  gemini4Neon?: never;
  geminiHelium: GeminiHeliumInput;
  gpt6_2Sol?: never;
  gpt6_3Astra?: never;
};
export type ClaudeFable5_2Input = {
  effort?: ClaudeFable5_2Effort | null | undefined;
};
export type ClaudeOpus5_6Input = {
  effort?: ClaudeOpus5_6Effort | null | undefined;
};
export type ClaudeSonnet5_6Input = {
  effort?: ClaudeSonnet5_6Effort | null | undefined;
};
export type ClaudeHaiku5_5Input = {
  effort?: ClaudeHaiku5_5Effort | null | undefined;
};
export type Gpt6_2SolInput = {
  reasoningEffort?: Gpt6_2SolReasoningEffort | null | undefined;
};
export type Gpt6_3AstraInput = {
  reasoningEffort?: Gpt6_3AstraReasoningEffort | null | undefined;
};
export type Gemini4CarbonInput = {
  thinkingLevel?: Gemini4CarbonThinkingLevel | null | undefined;
};
export type Gemini4NeonInput = {
  thinkingLevel?: Gemini4NeonThinkingLevel | null | undefined;
};
export type GeminiHeliumInput = {
  thinkingLevel?: GeminiHeliumThinkingLevel | null | undefined;
};
export type useSendAiChatMessageSubscription$variables = {
  connections: ReadonlyArray<string>;
  conversationId?: string | null | undefined;
  documentIds?: ReadonlyArray<string> | null | undefined;
  message: string;
  model: AiChatModelInput;
};
export type useSendAiChatMessageSubscription$data = {
  readonly sendMessage: {
    readonly __typename: "AiMessageChunkEvent";
    readonly delta: string;
  } | {
    readonly __typename: "AiMessageCompleteEvent";
    readonly assistantMessageEdge: {
      readonly cursor: string;
      readonly node: {
        readonly id: string;
        readonly " $fragmentSpreads": FragmentRefs<"AiChatMessage_message">;
      };
    };
    readonly conversation: {
      readonly id: string;
      readonly lastUsedModel: {
        readonly " $fragmentSpreads": FragmentRefs<"AiChatModels_lastUsedModel">;
      } | null | undefined;
    };
    readonly conversationId: string;
    readonly userMessageEdge: {
      readonly cursor: string;
      readonly node: {
        readonly id: string;
        readonly " $fragmentSpreads": FragmentRefs<"AiChatMessage_message">;
      };
    };
  } | {
    readonly __typename: "AiMessageErrorEvent";
    readonly errorCode: ChatErrorCode;
    readonly userFacingErrorMessage: string;
  } | {
    readonly __typename: "AiMessageStartedEvent";
    readonly conversationId: string;
  } | {
    readonly __typename: "AiMessageThinkingChunkEvent";
    readonly delta: string;
  } | {
    // This will never be '%other', but we need some
    // value in case none of the concrete values match.
    readonly __typename: "%other";
  };
};
export type useSendAiChatMessageSubscription = {
  response: useSendAiChatMessageSubscription$data;
  variables: useSendAiChatMessageSubscription$variables;
};

const node: ConcreteRequest = (function(){
var v0 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "connections"
},
v1 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "conversationId"
},
v2 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "documentIds"
},
v3 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "message"
},
v4 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "model"
},
v5 = [
  {
    "kind": "Variable",
    "name": "conversationId",
    "variableName": "conversationId"
  },
  {
    "kind": "Variable",
    "name": "documentIds",
    "variableName": "documentIds"
  },
  {
    "kind": "Variable",
    "name": "message",
    "variableName": "message"
  },
  {
    "kind": "Variable",
    "name": "model",
    "variableName": "model"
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
  "name": "conversationId",
  "storageKey": null
},
v8 = {
  "kind": "InlineFragment",
  "selections": [
    (v7/*:: as any*/)
  ],
  "type": "AiMessageStartedEvent",
  "abstractKey": null
},
v9 = [
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "delta",
    "storageKey": null
  }
],
v10 = {
  "kind": "InlineFragment",
  "selections": (v9/*:: as any*/),
  "type": "AiMessageThinkingChunkEvent",
  "abstractKey": null
},
v11 = {
  "kind": "InlineFragment",
  "selections": (v9/*:: as any*/),
  "type": "AiMessageChunkEvent",
  "abstractKey": null
},
v12 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v13 = {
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
v14 = {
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
v15 = {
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
v16 = {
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
v17 = {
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
v18 = {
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
v19 = {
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
v20 = {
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
v21 = {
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
v22 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "cursor",
  "storageKey": null
},
v23 = [
  (v22/*:: as any*/),
  {
    "alias": null,
    "args": null,
    "concreteType": "AiMessage",
    "kind": "LinkedField",
    "name": "node",
    "plural": false,
    "selections": [
      (v12/*:: as any*/),
      {
        "args": null,
        "kind": "FragmentSpread",
        "name": "AiChatMessage_message"
      }
    ],
    "storageKey": null
  }
],
v24 = {
  "kind": "InlineFragment",
  "selections": [
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "errorCode",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "userFacingErrorMessage",
      "storageKey": null
    }
  ],
  "type": "AiMessageErrorEvent",
  "abstractKey": null
},
v25 = [
  (v22/*:: as any*/),
  {
    "alias": null,
    "args": null,
    "concreteType": "AiMessage",
    "kind": "LinkedField",
    "name": "node",
    "plural": false,
    "selections": [
      (v12/*:: as any*/),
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
          (v6/*:: as any*/),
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
      }
    ],
    "storageKey": null
  }
],
v26 = [
  {
    "kind": "Variable",
    "name": "connections",
    "variableName": "connections"
  }
];
return {
  "fragment": {
    "argumentDefinitions": [
      (v0/*:: as any*/),
      (v1/*:: as any*/),
      (v2/*:: as any*/),
      (v3/*:: as any*/),
      (v4/*:: as any*/)
    ],
    "kind": "Fragment",
    "metadata": null,
    "name": "useSendAiChatMessageSubscription",
    "selections": [
      {
        "alias": null,
        "args": (v5/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "sendMessage",
        "plural": false,
        "selections": [
          (v6/*:: as any*/),
          (v8/*:: as any*/),
          (v10/*:: as any*/),
          (v11/*:: as any*/),
          {
            "kind": "InlineFragment",
            "selections": [
              (v7/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": "AiConversation",
                "kind": "LinkedField",
                "name": "conversation",
                "plural": false,
                "selections": [
                  (v12/*:: as any*/),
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
                          (v6/*:: as any*/),
                          (v13/*:: as any*/),
                          (v14/*:: as any*/),
                          (v15/*:: as any*/),
                          (v16/*:: as any*/),
                          (v17/*:: as any*/),
                          (v18/*:: as any*/),
                          (v19/*:: as any*/),
                          (v20/*:: as any*/),
                          (v21/*:: as any*/)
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
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "userMessageEdge",
                "plural": false,
                "selections": (v23/*:: as any*/),
                "storageKey": null
              },
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "assistantMessageEdge",
                "plural": false,
                "selections": (v23/*:: as any*/),
                "storageKey": null
              }
            ],
            "type": "AiMessageCompleteEvent",
            "abstractKey": null
          },
          (v24/*:: as any*/)
        ],
        "storageKey": null
      }
    ],
    "type": "Subscription",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": [
      (v1/*:: as any*/),
      (v3/*:: as any*/),
      (v4/*:: as any*/),
      (v2/*:: as any*/),
      (v0/*:: as any*/)
    ],
    "kind": "Operation",
    "name": "useSendAiChatMessageSubscription",
    "selections": [
      {
        "alias": null,
        "args": (v5/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "sendMessage",
        "plural": false,
        "selections": [
          (v6/*:: as any*/),
          (v8/*:: as any*/),
          (v10/*:: as any*/),
          (v11/*:: as any*/),
          {
            "kind": "InlineFragment",
            "selections": [
              (v7/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": "AiConversation",
                "kind": "LinkedField",
                "name": "conversation",
                "plural": false,
                "selections": [
                  (v12/*:: as any*/),
                  {
                    "alias": null,
                    "args": null,
                    "concreteType": null,
                    "kind": "LinkedField",
                    "name": "lastUsedModel",
                    "plural": false,
                    "selections": [
                      (v6/*:: as any*/),
                      {
                        "kind": "TypeDiscriminator",
                        "abstractKey": "__isAiMessageModel"
                      },
                      (v13/*:: as any*/),
                      (v14/*:: as any*/),
                      (v15/*:: as any*/),
                      (v16/*:: as any*/),
                      (v17/*:: as any*/),
                      (v18/*:: as any*/),
                      (v19/*:: as any*/),
                      (v20/*:: as any*/),
                      (v21/*:: as any*/)
                    ],
                    "storageKey": null
                  }
                ],
                "storageKey": null
              },
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "userMessageEdge",
                "plural": false,
                "selections": (v25/*:: as any*/),
                "storageKey": null
              },
              {
                "alias": null,
                "args": null,
                "filters": null,
                "handle": "appendEdge",
                "key": "",
                "kind": "LinkedHandle",
                "name": "userMessageEdge",
                "handleArgs": (v26/*:: as any*/)
              },
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "assistantMessageEdge",
                "plural": false,
                "selections": (v25/*:: as any*/),
                "storageKey": null
              },
              {
                "alias": null,
                "args": null,
                "filters": null,
                "handle": "appendEdge",
                "key": "",
                "kind": "LinkedHandle",
                "name": "assistantMessageEdge",
                "handleArgs": (v26/*:: as any*/)
              }
            ],
            "type": "AiMessageCompleteEvent",
            "abstractKey": null
          },
          (v24/*:: as any*/)
        ],
        "storageKey": null
      }
    ]
  },
  "params": {
    "cacheID": "6db11f6b143fb94ef92d1e6e65116ecb",
    "id": null,
    "metadata": {},
    "name": "useSendAiChatMessageSubscription",
    "operationKind": "subscription",
    "text": "subscription useSendAiChatMessageSubscription(\n  $conversationId: ID\n  $message: String!\n  $model: AiChatModelInput!\n  $documentIds: [ID!]\n) {\n  sendMessage(conversationId: $conversationId, message: $message, model: $model, documentIds: $documentIds) {\n    __typename\n    ... on AiMessageStartedEvent {\n      conversationId\n    }\n    ... on AiMessageThinkingChunkEvent {\n      delta\n    }\n    ... on AiMessageChunkEvent {\n      delta\n    }\n    ... on AiMessageCompleteEvent {\n      conversationId\n      conversation {\n        id\n        lastUsedModel {\n          __typename\n          ...AiChatModels_lastUsedModel\n        }\n      }\n      userMessageEdge {\n        cursor\n        node {\n          id\n          ...AiChatMessage_message\n        }\n      }\n      assistantMessageEdge {\n        cursor\n        node {\n          id\n          ...AiChatMessage_message\n        }\n      }\n    }\n    ... on AiMessageErrorEvent {\n      errorCode\n      userFacingErrorMessage\n    }\n  }\n}\n\nfragment AiChatMessage_message on AiMessage {\n  role\n  content\n  thinkingSummary\n  model {\n    __typename\n    label\n    effortLabel\n  }\n}\n\nfragment AiChatModels_lastUsedModel on AiMessageModel {\n  __isAiMessageModel: __typename\n  __typename\n  ... on ClaudeFable5_2MessageModel {\n    claudeFable5_2Effort: effort\n  }\n  ... on ClaudeOpus5_6MessageModel {\n    claudeOpus5_6Effort: effort\n  }\n  ... on ClaudeSonnet5_6MessageModel {\n    claudeSonnet5_6Effort: effort\n  }\n  ... on ClaudeHaiku5_5MessageModel {\n    claudeHaiku5_5Effort: effort\n  }\n  ... on Gpt6_2SolMessageModel {\n    gpt6_2SolEffort: reasoningEffort\n  }\n  ... on Gpt6_3AstraMessageModel {\n    gpt6_3AstraEffort: reasoningEffort\n  }\n  ... on Gemini4CarbonMessageModel {\n    gemini4CarbonEffort: thinkingLevel\n  }\n  ... on Gemini4NeonMessageModel {\n    gemini4NeonEffort: thinkingLevel\n  }\n  ... on GeminiHeliumMessageModel {\n    geminiHeliumEffort: thinkingLevel\n  }\n}\n"
  }
};
})();

(node as any).hash = "28c98371c78d70d07b00f9dcc75cfdb4";

export default node;
