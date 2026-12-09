/**
 * @generated SignedSource<<ab2e08e614ca92fd35047e3552ccd564>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ConcreteRequest } from 'relay-runtime';
export type CreateOrEditPostMutation$variables = {
  content: string;
  id?: number | null | undefined;
  title: string;
};
export type CreateOrEditPostMutation$data = {
  readonly postId: number | null | undefined;
};
export type CreateOrEditPostMutation = {
  response: CreateOrEditPostMutation$data;
  variables: CreateOrEditPostMutation$variables;
};

const node: ConcreteRequest = (function(){
var v0 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "content"
},
v1 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "id"
},
v2 = {
  "defaultValue": null,
  "kind": "LocalArgument",
  "name": "title"
},
v3 = [
  {
    "alias": "postId",
    "args": [
      {
        "kind": "Variable",
        "name": "content",
        "variableName": "content"
      },
      {
        "kind": "Variable",
        "name": "id",
        "variableName": "id"
      },
      {
        "kind": "Variable",
        "name": "title",
        "variableName": "title"
      }
    ],
    "kind": "ScalarField",
    "name": "createOrEditPost",
    "storageKey": null
  }
];
return {
  "fragment": {
    "argumentDefinitions": [
      (v0/*:: as any*/),
      (v1/*:: as any*/),
      (v2/*:: as any*/)
    ],
    "kind": "Fragment",
    "metadata": null,
    "name": "CreateOrEditPostMutation",
    "selections": (v3/*:: as any*/),
    "type": "Mutation",
    "abstractKey": null
  },
  "kind": "Request",
  "operation": {
    "argumentDefinitions": [
      (v1/*:: as any*/),
      (v2/*:: as any*/),
      (v0/*:: as any*/)
    ],
    "kind": "Operation",
    "name": "CreateOrEditPostMutation",
    "selections": (v3/*:: as any*/)
  },
  "params": {
    "cacheID": "131dbe643695e7cf4a540bdc19784ca6",
    "id": null,
    "metadata": {},
    "name": "CreateOrEditPostMutation",
    "operationKind": "mutation",
    "text": "mutation CreateOrEditPostMutation(\n  $id: Int\n  $title: String!\n  $content: String!\n) {\n  postId: createOrEditPost(id: $id, content: $content, title: $title)\n}\n"
  }
};
})();

(node as any).hash = "afcad0dfc7bcef17b9b0f0c30eb6571a";

export default node;
