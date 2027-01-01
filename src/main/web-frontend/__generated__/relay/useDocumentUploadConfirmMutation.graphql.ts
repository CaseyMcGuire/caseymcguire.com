/**
 * @generated SignedSource<<1f037cc79111fecb68f1a0dc5fced886>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type ConfirmDocumentUploadInput = {
  assetId: string;
};
export type useDocumentUploadConfirmMutation$variables = {
  input: ConfirmDocumentUploadInput;
};
export type useDocumentUploadConfirmMutation$data = {
  readonly confirmDocumentUpload: {
    readonly __typename: "FailedConfirmDocumentUpload";
    readonly failedDocument: {
      readonly id: string;
      readonly " $fragmentSpreads": FragmentRefs<"LibraryAssetRow_asset">;
    } | null | undefined;
    readonly userFacingErrorMessage: string;
  } | {
    readonly __typename: "SuccessfulConfirmDocumentUpload";
    readonly document: {
      readonly id: string;
      readonly " $fragmentSpreads": FragmentRefs<"LibraryAssetRow_asset">;
    };
  } | {
    // This will never be '%other', but we need some
    // value in case none of the concrete values match.
    readonly __typename: "%other";
  };
};
export type useDocumentUploadConfirmMutation = {
  response: useDocumentUploadConfirmMutation$data;
  variables: useDocumentUploadConfirmMutation$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "input"
  }
],
v1 = [
  {
    "kind": "Variable",
    "name": "input",
    "variableName": "input"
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
  "name": "id",
  "storageKey": null
},
v4 = [
  (v3/*:: as any*/),
  {
    "args": null,
    "kind": "FragmentSpread",
    "name": "LibraryAssetRow_asset"
  }
],
v5 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "userFacingErrorMessage",
  "storageKey": null
},
v6 = [
  (v3/*:: as any*/),
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "displayName",
    "storageKey": null
  },
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "status",
    "storageKey": null
  },
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "failureReason",
    "storageKey": null
  },
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "hasSearchableText",
    "storageKey": null
  },
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "formattedSize",
    "storageKey": null
  },
  {
    "alias": null,
    "args": null,
    "kind": "ScalarField",
    "name": "createdAt",
    "storageKey": null
  }
];
return {
  "fragment": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Fragment",
    "metadata": null,
    "name": "useDocumentUploadConfirmMutation",
    "selections": [
      {
        "alias": null,
        "args": (v1/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "confirmDocumentUpload",
        "plural": false,
        "selections": [
          (v2/*:: as any*/),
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
                "selections": (v4/*:: as any*/),
                "storageKey": null
              }
            ],
            "type": "SuccessfulConfirmDocumentUpload",
            "abstractKey": null
          },
          {
            "kind": "InlineFragment",
            "selections": [
              (v5/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": "Document",
                "kind": "LinkedField",
                "name": "failedDocument",
                "plural": false,
                "selections": (v4/*:: as any*/),
                "storageKey": null
              }
            ],
            "type": "FailedConfirmDocumentUpload",
            "abstractKey": null
          }
        ],
        "storageKey": null
      }
    ],
    "type": "Mutation",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "useDocumentUploadConfirmMutation",
    "selections": [
      {
        "alias": null,
        "args": (v1/*:: as any*/),
        "concreteType": null,
        "kind": "LinkedField",
        "name": "confirmDocumentUpload",
        "plural": false,
        "selections": [
          (v2/*:: as any*/),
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
                "selections": (v6/*:: as any*/),
                "storageKey": null
              }
            ],
            "type": "SuccessfulConfirmDocumentUpload",
            "abstractKey": null
          },
          {
            "kind": "InlineFragment",
            "selections": [
              (v5/*:: as any*/),
              {
                "alias": null,
                "args": null,
                "concreteType": "Document",
                "kind": "LinkedField",
                "name": "failedDocument",
                "plural": false,
                "selections": (v6/*:: as any*/),
                "storageKey": null
              }
            ],
            "type": "FailedConfirmDocumentUpload",
            "abstractKey": null
          }
        ],
        "storageKey": null
      }
    ]
  },
  "params": {
    "cacheID": "70e18d8275a197c084cb40b202600f1d",
    "id": null,
    "metadata": {},
    "name": "useDocumentUploadConfirmMutation",
    "operationKind": "mutation",
    "text": "mutation useDocumentUploadConfirmMutation(\n  $input: ConfirmDocumentUploadInput!\n) {\n  confirmDocumentUpload(input: $input) {\n    __typename\n    ... on SuccessfulConfirmDocumentUpload {\n      document {\n        id\n        ...LibraryAssetRow_asset\n      }\n    }\n    ... on FailedConfirmDocumentUpload {\n      userFacingErrorMessage\n      failedDocument {\n        id\n        ...LibraryAssetRow_asset\n      }\n    }\n  }\n}\n\nfragment LibraryAssetRow_asset on Document {\n  id\n  displayName\n  status\n  failureReason\n  hasSearchableText\n  formattedSize\n  createdAt\n}\n"
  }
};
})();

(node as any).hash = "7b9725c76d26dee7c3878fa18db653c6";

export default node;
