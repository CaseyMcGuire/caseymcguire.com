/**
 * @generated SignedSource<<2c13da117c6b760c7c7bafe8ad972d23>>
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
  readonly asset: {
    readonly __typename: "AssetNotFoundResponse";
    readonly userFacingErrorMessage: string;
  } | {
    readonly __typename: "SuccessfulAssetResponse";
    readonly asset: {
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
    "name": "asset",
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
            "concreteType": "Asset",
            "kind": "LinkedField",
            "name": "asset",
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
        "type": "SuccessfulAssetResponse",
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
        "type": "AssetNotFoundResponse",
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
    "cacheID": "5bc335655c6f83b66400b12108380177",
    "id": null,
    "metadata": {},
    "name": "LibraryAssetEditPageQuery",
    "operationKind": "query",
    "text": "query LibraryAssetEditPageQuery(\n  $id: ID!\n) {\n  asset(id: $id) {\n    __typename\n    ... on SuccessfulAssetResponse {\n      asset {\n        id\n        displayName\n      }\n    }\n    ... on AssetNotFoundResponse {\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "2690cc198a84593c4c673f6d90908e4f";

export default node;
