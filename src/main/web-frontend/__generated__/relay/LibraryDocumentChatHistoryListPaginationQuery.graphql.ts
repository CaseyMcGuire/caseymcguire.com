/**
 * @generated SignedSource<<851bfff78421a6e0b51e2445d0eb5b28>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type LibraryDocumentChatHistoryListPaginationQuery$variables = {
  after?: string | null | undefined;
  documentId: string;
  first?: number | null | undefined;
};
export type LibraryDocumentChatHistoryListPaginationQuery$data = {
  readonly " $fragmentSpreads": FragmentRefs<"LibraryDocumentChatHistoryList_query">;
};
export type LibraryDocumentChatHistoryListPaginationQuery = {
  response: LibraryDocumentChatHistoryListPaginationQuery$data;
  variables: LibraryDocumentChatHistoryListPaginationQuery$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "after"
  },
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "documentId"
  },
  {
    "defaultValue": 20,
    "kind": "LocalArgument",
    "name": "first"
  }
],
v1 = {
  "kind": "Variable",
  "name": "after",
  "variableName": "after"
},
v2 = {
  "kind": "Variable",
  "name": "first",
  "variableName": "first"
},
v3 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "__typename",
  "storageKey": null
},
v4 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
},
v5 = [
  (v1/*:: as any*/),
  (v2/*:: as any*/)
];
return {
  "fragment": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Fragment",
    "metadata": null,
    "name": "LibraryDocumentChatHistoryListPaginationQuery",
    "selections": [
      {
        "args": [
          (v1/*:: as any*/),
          {
            "kind": "Variable",
            "name": "documentId",
            "variableName": "documentId"
          },
          (v2/*:: as any*/)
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
    "name": "LibraryDocumentChatHistoryListPaginationQuery",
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
          (v3/*:: as any*/),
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
                  (v4/*:: as any*/),
                  {
                    "alias": null,
                    "args": (v5/*:: as any*/),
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
                              (v4/*:: as any*/),
                              {
                                "alias": null,
                                "args": null,
                                "kind": "ScalarField",
                                "name": "title",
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
                    "storageKey": null
                  },
                  {
                    "alias": null,
                    "args": (v5/*:: as any*/),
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
    "cacheID": "f773c1cfa85e7129dc487b70e01ae7fa",
    "id": null,
    "metadata": {},
    "name": "LibraryDocumentChatHistoryListPaginationQuery",
    "operationKind": "query",
    "text": "query LibraryDocumentChatHistoryListPaginationQuery(\n  $after: String\n  $documentId: ID!\n  $first: Int = 20\n) {\n  ...LibraryDocumentChatHistoryList_query_1yxvph\n}\n\nfragment LibraryDocumentChatHistoryList_query_1yxvph on Query {\n  document(id: $documentId) {\n    __typename\n    ... on SuccessfulDocumentResponse {\n      document {\n        id\n        aiConversations(first: $first, after: $after) {\n          edges {\n            node {\n              id\n              title\n              __typename\n            }\n            cursor\n          }\n          pageInfo {\n            endCursor\n            hasNextPage\n          }\n        }\n      }\n    }\n    ... on DocumentNotFoundResponse {\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "824fe6af95be8ca2e049f5748d53c8ef";

export default node;
