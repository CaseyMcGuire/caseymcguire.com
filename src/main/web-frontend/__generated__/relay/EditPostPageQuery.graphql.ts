/**
 * @generated SignedSource<<e4ac682942a0fca5cfa900d19c4b8325>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
export type EditPostPageQuery$variables = {
  postId: number;
};
export type EditPostPageQuery$data = {
  readonly post: {
    readonly contents: string;
    readonly title: string;
  } | null | undefined;
};
export type EditPostPageQuery = {
  response: EditPostPageQuery$data;
  variables: EditPostPageQuery$variables;
};

const node: ConcreteRequest = (function(){
var v0 = [
  {
    "defaultValue": null,
    "kind": "LocalArgument",
    "name": "postId"
  }
],
v1 = [
  {
    "alias": null,
    "args": [
      {
        "kind": "Variable",
        "name": "id",
        "variableName": "postId"
      }
    ],
    "concreteType": "Post",
    "kind": "LinkedField",
    "name": "post",
    "plural": false,
    "selections": [
      {
        "alias": null,
        "args": null,
        "kind": "ScalarField",
        "name": "title",
        "storageKey": null
      },
      {
        "alias": null,
        "args": null,
        "kind": "ScalarField",
        "name": "contents",
        "storageKey": null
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
    "name": "EditPostPageQuery",
    "selections": (v1/*:: as any*/),
    "type": "Query",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": (v0/*:: as any*/),
    "kind": "Operation",
    "name": "EditPostPageQuery",
    "selections": (v1/*:: as any*/)
  },
  "params": {
    "cacheID": "1e3e43bba55e98fbab6a0c3640a6361d",
    "id": null,
    "metadata": {},
    "name": "EditPostPageQuery",
    "operationKind": "query",
    "text": "query EditPostPageQuery(\n  $postId: Int!\n) {\n  post(id: $postId) {\n    title\n    contents\n  }\n}\n"
  }
};
})();

(node as any).hash = "0930cb2d5485c4194bd7cebcdc2cbedb";

export default node;
