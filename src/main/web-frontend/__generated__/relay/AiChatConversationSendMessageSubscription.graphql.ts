/**
 * @generated SignedSource<<0c3a3cf30a295ebb5ba96824f21187c2>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type AiChatModel = "CLAUDE_FABLE_5_2" | "CLAUDE_HAIKU_5_5" | "CLAUDE_OPUS_5_6" | "CLAUDE_SONNET_5_6" | "GEMINI_4_CARBON" | "GEMINI_4_NEON" | "GEMINI_HELIUM" | "GPT_6_2_SOL" | "GPT_6_3_ASTRA" | "%future added value";
export type ChatErrorCode = "CONVERSATION_NOT_FOUND" | "MODEL_NOT_AVAILABLE" | "NOT_LOGGED_IN" | "UNKNOWN" | "%future added value";
export type ClaudeFable5_2Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeHaiku5_5Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeOpus5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type ClaudeSonnet5_6Effort = "HIGH" | "LOW" | "MAX" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gemini4CarbonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type Gemini4NeonThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "%future added value";
export type GeminiHeliumThinkingLevel = "HIGH" | "LOW" | "MEDIUM" | "MINIMAL" | "%future added value";
export type Gpt6_2SolReasoningEffort = "HIGH" | "LOW" | "MEDIUM" | "XHIGH" | "%future added value";
export type Gpt6_3AstraReasoningEffort = "HIGH" | "LOW" | "MEDIUM" | "XHIGH" | "%future added value";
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
export type AiChatConversationSendMessageSubscription$variables = {
  connections: ReadonlyArray<string>;
  conversationId?: string | null | undefined;
  message: string;
  model: AiChatModelInput;
};
export type AiChatConversationSendMessageSubscription$data = {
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
      readonly lastUsedModel: AiChatModel | null | undefined;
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
    // This will never be '%other', but we need some
    // value in case none of the concrete values match.
    readonly __typename: "%other";
  };
};
export type AiChatConversationSendMessageSubscription = {
  response: AiChatConversationSendMessageSubscription$data;
  variables: AiChatConversationSendMessageSubscription$variables;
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
  "name": "message"
},
v3 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "model"
},
v4 = [
  {
    "kind": "Variable",
    "name": "conversationId",
    "variableName": "conversationId"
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
v5 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "__typename",
  "storageKey": null
},
v6 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "conversationId",
  "storageKey": null
},
v7 = {
  "kind": "InlineFragment",
  "selections": [
    (v6/*:: as any*/)
  ],
  "type": "AiMessageStartedEvent",
  "abstractKey": null
},
v8 = {
  "kind": "InlineFragment",
  "selections": [
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "delta",
      "storageKey": null
    }
  ],
  "type": "AiMessageChunkEvent",
  "abstractKey": null
},
v9 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v10 = {
  "alias": null,
  "args": null,
  "concreteType": "AiConversation",
  "kind": "LinkedField",
  "name": "conversation",
  "plural": false,
  "selections": [
    (v9/*:: as any*/),
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "lastUsedModel",
      "storageKey": null
    }
  ],
  "storageKey": null
},
v11 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "cursor",
  "storageKey": null
},
v12 = [
  (v11/*:: as any*/),
  {
    "alias": null,
    "args": null,
    "concreteType": "AiMessage",
    "kind": "LinkedField",
    "name": "node",
    "plural": false,
    "selections": [
      (v9/*:: as any*/),
      {
        "args": null,
        "kind": "FragmentSpread",
        "name": "AiChatMessage_message"
      }
    ],
    "storageKey": null
  }
],
v13 = {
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
v14 = [
  (v11/*:: as any*/),
  {
    "alias": null,
    "args": null,
    "concreteType": "AiMessage",
    "kind": "LinkedField",
    "name": "node",
    "plural": false,
    "selections": [
      (v9/*:: as any*/),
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
          (v5/*:: as any*/),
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
    "storageKey": null
  }
],
v15 = [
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
      (v3/*:: as any*/)
    ],
    "kind": "Fragment",
    "metadata": null,
    "name": "AiChatConversationSendMessageSubscription",
    "selections": [
      {
        "alias": null,
        "args": (v4/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "sendMessage",
        "plural": false,
        "selections": [
          (v5/*:: as any*/),
          (v7/*:: as any*/),
          (v8/*:: as any*/),
          {
            "kind": "InlineFragment",
            "selections": [
              (v6/*:: as any*/),
              (v10/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "userMessageEdge",
                "plural": false,
                "selections": (v12/*:: as any*/),
                "storageKey": null
              },
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "assistantMessageEdge",
                "plural": false,
                "selections": (v12/*:: as any*/),
                "storageKey": null
              }
            ],
            "type": "AiMessageCompleteEvent",
            "abstractKey": null
          },
          (v13/*:: as any*/)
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
      (v2/*:: as any*/),
      (v3/*:: as any*/),
      (v0/*:: as any*/)
    ],
    "kind": "Operation",
    "name": "AiChatConversationSendMessageSubscription",
    "selections": [
      {
        "alias": null,
        "args": (v4/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "sendMessage",
        "plural": false,
        "selections": [
          (v5/*:: as any*/),
          (v7/*:: as any*/),
          (v8/*:: as any*/),
          {
            "kind": "InlineFragment",
            "selections": [
              (v6/*:: as any*/),
              (v10/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "userMessageEdge",
                "plural": false,
                "selections": (v14/*:: as any*/),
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
                "handleArgs": (v15/*:: as any*/)
              },
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "assistantMessageEdge",
                "plural": false,
                "selections": (v14/*:: as any*/),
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
                "handleArgs": (v15/*:: as any*/)
              }
            ],
            "type": "AiMessageCompleteEvent",
            "abstractKey": null
          },
          (v13/*:: as any*/)
        ],
        "storageKey": null
      }
    ]
  },
  "params": {
    "cacheID": "a329d9b5b359a465963866f60e1540fe",
    "id": null,
    "metadata": {},
    "name": "AiChatConversationSendMessageSubscription",
    "operationKind": "subscription",
    "text": "subscription AiChatConversationSendMessageSubscription(\n  $conversationId: ID\n  $message: String!\n  $model: AiChatModelInput!\n) {\n  sendMessage(conversationId: $conversationId, message: $message, model: $model) {\n    __typename\n    ... on AiMessageStartedEvent {\n      conversationId\n    }\n    ... on AiMessageChunkEvent {\n      delta\n    }\n    ... on AiMessageCompleteEvent {\n      conversationId\n      conversation {\n        id\n        lastUsedModel\n      }\n      userMessageEdge {\n        cursor\n        node {\n          id\n          ...AiChatMessage_message\n        }\n      }\n      assistantMessageEdge {\n        cursor\n        node {\n          id\n          ...AiChatMessage_message\n        }\n      }\n    }\n    ... on AiMessageErrorEvent {\n      errorCode\n      userFacingErrorMessage\n    }\n  }\n}\n\nfragment AiChatMessage_message on AiMessage {\n  role\n  content\n  model {\n    __typename\n    ... on ClaudeFable5_2MessageModel {\n      claudeFable5_2Effort: effort\n    }\n    ... on ClaudeOpus5_6MessageModel {\n      claudeOpus5_6Effort: effort\n    }\n    ... on ClaudeSonnet5_6MessageModel {\n      claudeSonnet5_6Effort: effort\n    }\n    ... on ClaudeHaiku5_5MessageModel {\n      claudeHaiku5_5Effort: effort\n    }\n    ... on Gpt6_2SolMessageModel {\n      gpt6_2SolEffort: reasoningEffort\n    }\n    ... on Gpt6_3AstraMessageModel {\n      gpt6_3AstraEffort: reasoningEffort\n    }\n    ... on Gemini4CarbonMessageModel {\n      gemini4CarbonEffort: thinkingLevel\n    }\n    ... on Gemini4NeonMessageModel {\n      gemini4NeonEffort: thinkingLevel\n    }\n    ... on GeminiHeliumMessageModel {\n      geminiHeliumEffort: thinkingLevel\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "7ab7f8ef5f292d85a993172a5bcc2ab1";

export default node;
