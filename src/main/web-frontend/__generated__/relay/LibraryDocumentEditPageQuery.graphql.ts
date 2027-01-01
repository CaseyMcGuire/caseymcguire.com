/**
 * @generated SignedSource<<7c02c665d08bb6b8e5f005333a89ed2d>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
export type LibraryDocumentEditPageQuery$variables = {
  id: string;
};
export type LibraryDocumentEditPageQuery$data = {
  readonly document: {
    readonly __typename: "DocumentNotFoundResponse";
    readonly userFacingErrorMessage: string;
  } | {
    readonly __typename: "SuccessfulDocumentResponse";
    readonly document: {
      readonly displayName: string;
      readonly id: string;
    };
  } | {
    // This will never be '%other', but we need some
    // value in case none of the concrete values match.
    readonly __typename: "%other";
  };
};
export type LibraryDocumentEditPageQuery = {
  response: LibraryDocumentEditPageQuery$data;
  variables: LibraryDocumentEditPageQuery$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "id"
  }
],
v1 = [
  {
    "alias": null,
    "args": [
      {
        "kind": "Variable",
        "name": "id",
        "variableName": "id"
      }
    ],
    "concreteType": null,
    "kind": "LinkedField",
    "name": "document",
    "plural": false,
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
          {
            "alias": null,
            "args": null,
            "concreteType": "Document",
            "kind": "LinkedField",
            "name": "document",
            "plural": false,
            "selections": [
              {
                "alias": null,
                "args": null,
                "kind": "ScalarField",
                "name": "id",
                "storageKey": null
              },
              {
                "alias": null,
                "args": null,
                "kind": "ScalarField",
                "name": "displayName",
                "storageKey": null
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
];
return {
  "fragment": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Fragment",
    "metadata": null,
    "name": "LibraryDocumentEditPageQuery",
    "selections": (v1/*:: as any*/),
    "type": "Query",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "LibraryDocumentEditPageQuery",
    "selections": (v1/*:: as any*/)
  },
  "params": {
    "cacheID": "0e53e28d43b6cce209281e9ec51b5b17",
    "id": null,
    "metadata": {},
    "name": "LibraryDocumentEditPageQuery",
    "operationKind": "query",
    "text": "query LibraryDocumentEditPageQuery(\n  $id: ID!\n) {\n  document(id: $id) {\n    __typename\n    ... on SuccessfulDocumentResponse {\n      document {\n        id\n        displayName\n      }\n    }\n    ... on DocumentNotFoundResponse {\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "c1ad4d2f79e0a3ae1844280de7c51466";

export default node;
