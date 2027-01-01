/**
 * @generated SignedSource<<3bdb2343cbf72a7711a476ac84c978f0>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
export type GenerateDocumentTableOfContentsInput = {
  assetId: string;
};
export type useTableOfContentsGenerationMutation$variables = {
  input: GenerateDocumentTableOfContentsInput;
};
export type useTableOfContentsGenerationMutation$data = {
  readonly generateDocumentTableOfContents: {
    readonly __typename: "FailedGenerateDocumentTableOfContents";
    readonly userFacingErrorMessage: string;
  } | {
    readonly __typename: "SuccessfulGenerateDocumentTableOfContents";
    readonly tableOfContents: any;
  } | {
    // This will never be '%other', but we need some
    // value in case none of the concrete values match.
    readonly __typename: "%other";
  };
};
export type useTableOfContentsGenerationMutation = {
  response: useTableOfContentsGenerationMutation$data;
  variables: useTableOfContentsGenerationMutation$variables;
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
    "name": "generateDocumentTableOfContents",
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
            "kind": "ScalarField",
            "name": "tableOfContents",
            "storageKey": null
          }
        ],
        "type": "SuccessfulGenerateDocumentTableOfContents",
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
        "type": "FailedGenerateDocumentTableOfContents",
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
    "name": "useTableOfContentsGenerationMutation",
    "selections": (v1/*:: as any*/),
    "type": "Mutation",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "useTableOfContentsGenerationMutation",
    "selections": (v1/*:: as any*/)
  },
  "params": {
    "cacheID": "e51a4e322935f79b04e61d3c67f37bce",
    "id": null,
    "metadata": {},
    "name": "useTableOfContentsGenerationMutation",
    "operationKind": "mutation",
    "text": "mutation useTableOfContentsGenerationMutation(\n  $input: GenerateDocumentTableOfContentsInput!\n) {\n  generateDocumentTableOfContents(input: $input) {\n    __typename\n    ... on SuccessfulGenerateDocumentTableOfContents {\n      tableOfContents\n    }\n    ... on FailedGenerateDocumentTableOfContents {\n      userFacingErrorMessage\n    }\n  }\n}\n"
  }
};
})();

(node as any).hash = "96368b490d1dd54eeedb31f61fba2728";

export default node;
