/**
 * @generated SignedSource<<aaa521e62b995d7001e99170e65e73de>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
export type UpdateAssetInput = {
  assetId: string;
  patches: ReadonlyArray<AssetPatch>;
};
export type AssetPatch = {
  setDisplayName: string;
};
export type useAssetEditFormMutation$variables = {
  input: UpdateAssetInput;
};
export type useAssetEditFormMutation$data = {
  readonly updateAsset: {
    readonly __typename: "FailedUpdateAsset";
    readonly invalidField: string | null | undefined;
    readonly userFacingErrorMessage: string;
  } | {
    readonly __typename: "SuccessfulUpdateAsset";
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
export type useAssetEditFormMutation = {
  response: useAssetEditFormMutation$data;
  variables: useAssetEditFormMutation$variables;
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
    "alias": null,
    "args": [
      {
        "kind": "Variable",
        "name": "input",
        "variableName": "input"
      }
    ],
    "concreteType": null,
    "kind": "LinkedField",
    "name": "updateAsset",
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
        "type": "SuccessfulUpdateAsset",
        "abstractKey": null
      },
      {
        "kind": "InlineFragment",
        "selections": [
          {
            "alias": null,
            "args": null,
            "kind": "ScalarField",
            "name": "invalidField",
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
        "type": "FailedUpdateAsset",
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
    "name": "useAssetEditFormMutation",
    "selections": (v1/*:: as any*/),
    "type": "Mutation",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "useAssetEditFormMutation",
    "selections": (v1/*:: as any*/)
  },
  "params": {
    "cacheID": "152b6ab3e1d02f2a00710a91823b98c5",
    "id": null,
    "metadata": {},
    "name": "useAssetEditFormMutation",
    "operationKind": "mutation",
    "text": "mutation useAssetEditFormMutation(\n  $input: UpdateAssetInput!\n) {\n  updateAsset(input: $input) {\n    __typename\n    ... on SuccessfulUpdateAsset {\n      asset {\n        id\n        displayName\n      }\n    }\n    ... on FailedUpdateAsset {\n      invalidField\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "361c6958438faed5c5f0285631f96103";

export default node;
