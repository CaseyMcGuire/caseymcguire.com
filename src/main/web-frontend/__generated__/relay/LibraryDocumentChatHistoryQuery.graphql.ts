/**
 * @generated SignedSource<<cda81d9accb037f226c4a5f6c91a71b5>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type LibraryDocumentChatHistoryQuery$variables = {
  documentId: string;
};
export type LibraryDocumentChatHistoryQuery$data = {
  readonly " $fragmentSpreads": FragmentRefs<"LibraryDocumentChatHistoryList_query">;
};
export type LibraryDocumentChatHistoryQuery = {
  response: LibraryDocumentChatHistoryQuery$data;
  variables: LibraryDocumentChatHistoryQuery$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "documentId"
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
  "name": "id",
  "storageKey": null
},
v3 = [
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
    "name": "LibraryDocumentChatHistoryQuery",
    "selections": [
      {
        "args": [
          {
            "kind": "Variable",
            "name": "documentId",
            "variableName": "documentId"
          }
        ],
        "kind": "FragmentSpread",
        "name": "LibraryDocumentChatHistoryList_query"
      }
    ],
    "type": "Query",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "LibraryDocumentChatHistoryQuery",
    "selections": [
      {
        "alias": null,
        "args": [
          {
            "kind": "Variable",
            "name": "id",
            "variableName": "documentId"
          }
        ],
        "concreteType": null,
        "kind": "LinkedField",
        "name": "document",
        "plural": false,
        "selections": [
          (v1/*:: as any*/),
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
                  (v2/*:: as any*/),
                  {
                    "alias": null,
                    "args": (v3/*:: as any*/),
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
                              (v2/*:: as any*/),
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
                    "storageKey": "aiConversations(first:20)"
                  },
                  {
                    "alias": null,
                    "args": (v3/*:: as any*/),
                    "filters": null,
                    "handle": "connection",
                    "key": "LibraryDocumentChatHistoryList_aiConversations",
                    "kind": "LinkedHandle",
                    "name": "aiConversations"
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
    "cacheID": "efb1a191cac816f926535f65ec49f79b",
    "id": null,
    "metadata": {},
    "name": "LibraryDocumentChatHistoryQuery",
    "operationKind": "query",
    "text": "query LibraryDocumentChatHistoryQuery(\n  $documentId: ID!\n) {\n  ...LibraryDocumentChatHistoryList_query_1aWiwy\n}\n\nfragment LibraryDocumentChatHistoryList_query_1aWiwy on Query {\n  document(id: $documentId) {\n    __typename\n    ... on SuccessfulDocumentResponse {\n      document {\n        id\n        aiConversations(first: 20) {\n          edges {\n            node {\n              id\n              title\n              __typename\n            }\n            cursor\n          }\n          pageInfo {\n            endCursor\n            hasNextPage\n          }\n        }\n      }\n    }\n    ... on DocumentNotFoundResponse {\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "239ad19e96d680f57f56eb996646bd2f";

export default node;
