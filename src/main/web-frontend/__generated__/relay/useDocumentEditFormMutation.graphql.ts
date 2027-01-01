/**
 * @generated SignedSource<<edb6a8c7329f72cc42685efea46beff2>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
export type UpdateDocumentInput = {
  assetId: string;
  patches: ReadonlyArray<DocumentPatch>;
};
export type DocumentPatch = {
  setDisplayName: string;
  setTableOfContents?: never;
} | {
  setDisplayName?: never;
  setTableOfContents: any;
};
export type useDocumentEditFormMutation$variables = {
  input: UpdateDocumentInput;
};
export type useDocumentEditFormMutation$data = {
  readonly updateDocument: {
    readonly __typename: "FailedUpdateDocument";
    readonly invalidField: string | null | undefined;
    readonly userFacingErrorMessage: string;
  } | {
    readonly __typename: "SuccessfulUpdateDocument";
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
export type useDocumentEditFormMutation = {
  response: useDocumentEditFormMutation$data;
  variables: useDocumentEditFormMutation$variables;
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
    "name": "updateDocument",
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
        "type": "SuccessfulUpdateDocument",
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
        "type": "FailedUpdateDocument",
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
    "name": "useDocumentEditFormMutation",
    "selections": (v1/*:: as any*/),
    "type": "Mutation",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "useDocumentEditFormMutation",
    "selections": (v1/*:: as any*/)
  },
  "params": {
    "cacheID": "96cb7f2513fd6e7e521c0d8f8b4f5c9f",
    "id": null,
    "metadata": {},
    "name": "useDocumentEditFormMutation",
    "operationKind": "mutation",
    "text": "mutation useDocumentEditFormMutation(\n  $input: UpdateDocumentInput!\n) {\n  updateDocument(input: $input) {\n    __typename\n    ... on SuccessfulUpdateDocument {\n      document {\n        id\n        displayName\n      }\n    }\n    ... on FailedUpdateDocument {\n      invalidField\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "0fd538b94e53b9fade54ab001d5e1498";

export default node;
