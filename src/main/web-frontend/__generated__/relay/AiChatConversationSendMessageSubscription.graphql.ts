/**
 * @generated SignedSource<<fb29190e3da28c7e6890553f455a74c1>>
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
    readonly __typename: "AiMessageThinkingChunkEvent";
    readonly delta: string;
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
v8 = [
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "delta",
    "storageKey": null
  }
],
v9 = {
  "kind": "InlineFragment",
  "selections": (v8/*:: as any*/),
  "type": "AiMessageThinkingChunkEvent",
  "abstractKey": null
},
v10 = {
  "kind": "InlineFragment",
  "selections": (v8/*:: as any*/),
  "type": "AiMessageChunkEvent",
  "abstractKey": null
},
v11 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v12 = {
  "alias": null,
  "args": null,
  "concreteType": "AiConversation",
  "kind": "LinkedField",
  "name": "conversation",
  "plural": false,
  "selections": [
    (v11/*:: as any*/),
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
v13 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "cursor",
  "storageKey": null
},
v14 = [
  (v13/*:: as any*/),
  {
    "alias": null,
    "args": null,
    "concreteType": "AiMessage",
    "kind": "LinkedField",
    "name": "node",
    "plural": false,
    "selections": [
      (v11/*:: as any*/),
      {
        "args": null,
        "kind": "FragmentSpread",
        "name": "AiChatMessage_message"
      }
    ],
    "storageKey": null
  }
],
v15 = {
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
v16 = [
  (v13/*:: as any*/),
  {
    "alias": null,
    "args": null,
    "concreteType": "AiMessage",
    "kind": "LinkedField",
    "name": "node",
    "plural": false,
    "selections": [
      (v11/*:: as any*/),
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
          (v5/*:: as any*/),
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
v17 = [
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
          (v9/*:: as any*/),
          (v10/*:: as any*/),
          {
            "kind": "InlineFragment",
            "selections": [
              (v6/*:: as any*/),
              (v12/*:: as any*/),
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
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "assistantMessageEdge",
                "plural": false,
                "selections": (v14/*:: as any*/),
                "storageKey": null
              }
            ],
            "type": "AiMessageCompleteEvent",
            "abstractKey": null
          },
          (v15/*:: as any*/)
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
          (v9/*:: as any*/),
          (v10/*:: as any*/),
          {
            "kind": "InlineFragment",
            "selections": [
              (v6/*:: as any*/),
              (v12/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "userMessageEdge",
                "plural": false,
                "selections": (v16/*:: as any*/),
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
                "handleArgs": (v17/*:: as any*/)
              },
              {
                "alias": null,
                "args": null,
                "concreteType": "AiMessageEdge",
                "kind": "LinkedField",
                "name": "assistantMessageEdge",
                "plural": false,
                "selections": (v16/*:: as any*/),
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
                "handleArgs": (v17/*:: as any*/)
              }
            ],
            "type": "AiMessageCompleteEvent",
            "abstractKey": null
          },
          (v15/*:: as any*/)
        ],
        "storageKey": null
      }
    ]
  },
  "params": {
    "cacheID": "9e88f1589d96fd9a684f47eef04c9f93",
    "id": null,
    "metadata": {},
    "name": "AiChatConversationSendMessageSubscription",
    "operationKind": "subscription",
    "text": "subscription AiChatConversationSendMessageSubscription(\n  $conversationId: ID\n  $message: String!\n  $model: AiChatModelInput!\n) {\n  sendMessage(conversationId: $conversationId, message: $message, model: $model) {\n    __typename\n    ... on AiMessageStartedEvent {\n      conversationId\n    }\n    ... on AiMessageThinkingChunkEvent {\n      delta\n    }\n    ... on AiMessageChunkEvent {\n      delta\n    }\n    ... on AiMessageCompleteEvent {\n      conversationId\n      conversation {\n        id\n        lastUsedModel\n      }\n      userMessageEdge {\n        cursor\n        node {\n          id\n          ...AiChatMessage_message\n        }\n      }\n      assistantMessageEdge {\n        cursor\n        node {\n          id\n          ...AiChatMessage_message\n        }\n      }\n    }\n    ... on AiMessageErrorEvent {\n      errorCode\n      userFacingErrorMessage\n    }\n  }\n}\n\nfragment AiChatMessage_message on AiMessage {\n  role\n  content\n  thinkingSummary\n  model {\n    __typename\n    label\n    effortLabel\n  }\n}\n"
  }
};
})();

(node as any).hash = "80c2c2b3de916b5dc30e3cee3df4e4b4";

export default node;
