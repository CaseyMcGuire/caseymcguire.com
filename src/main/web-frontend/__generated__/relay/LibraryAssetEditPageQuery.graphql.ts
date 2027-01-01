/**
 * @generated SignedSource<<ddf21e64c7f5f7e4539485bfd7a9e633>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
export type LibraryAssetEditPageQuery$variables = {
  id: string;
};
export type LibraryAssetEditPageQuery$data = {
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
export type LibraryAssetEditPageQuery = {
  response: LibraryAssetEditPageQuery$data;
  variables: LibraryAssetEditPageQuery$variables;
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
    "name": "LibraryAssetEditPageQuery",
    "selections": (v1/*:: as any*/),
    "type": "Query",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "LibraryAssetEditPageQuery",
    "selections": (v1/*:: as any*/)
  },
  "params": {
    "cacheID": "bdd3a2c4f2e9fa3e9e634b11e2fb5daa",
    "id": null,
    "metadata": {},
    "name": "LibraryAssetEditPageQuery",
    "operationKind": "query",
    "text": "query LibraryAssetEditPageQuery(\n  $id: ID!\n) {\n  document(id: $id) {\n    __typename\n    ... on SuccessfulDocumentResponse {\n      document {\n        id\n        displayName\n      }\n    }\n    ... on DocumentNotFoundResponse {\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "ead5c9c2799e7e1ea4cecce89c2bef42";

export default node;
