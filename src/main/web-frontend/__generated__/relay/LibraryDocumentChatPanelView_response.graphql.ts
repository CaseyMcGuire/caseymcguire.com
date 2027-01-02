/**
 * @generated SignedSource<<1a7af31417bbb445aeb594f663dd06d9>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
import { FragmentRefs } from "relay-runtime";
export type LibraryDocumentChatPanelView_response$data = {
  readonly __typename: "DocumentNotFoundResponse";
  readonly userFacingErrorMessage: string;
  readonly " $fragmentType": "LibraryDocumentChatPanelView_response";
} | {
  readonly __typename: "SuccessfulDocumentResponse";
  readonly document: {
    readonly id: string;
    readonly latestAiConversations: {
      readonly edges: ReadonlyArray<{
        readonly node: {
          readonly id: string;
          readonly " $fragmentSpreads": FragmentRefs<"AiChatConversation_conversation">;
        };
      }>;
    } | null | undefined;
  };
  readonly " $fragmentType": "LibraryDocumentChatPanelView_response";
} | {
  // This will never be '%other', but we need some
  // value in case none of the concrete values match.
  readonly __typename: "%other";
  readonly " $fragmentType": "LibraryDocumentChatPanelView_response";
};
export type LibraryDocumentChatPanelView_response$key = {
  readonly " $data"?: LibraryDocumentChatPanelView_response$data;
  readonly " $fragmentSpreads": FragmentRefs<"LibraryDocumentChatPanelView_response">;
};

const node: ReaderFragment = (function(){
var v0 = {
  "alias": null,
  "args": null,
  "kind": "ScalarField",
  "name": "id",
  "storageKey": null
};
return {
  "argumentDefinitions": [],
  "kind": "Fragment",
  "metadata": null,
  "name": "LibraryDocumentChatPanelView_response",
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
            (v0/*:: as any*/),
            {
              "alias": "latestAiConversations",
              "args": [
                {
                  "kind": "Literal",
                  "name": "first",
                  "value": 1
                }
              ],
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
                        (v0/*:: as any*/),
                        {
                          "args": null,
                          "kind": "FragmentSpread",
                          "name": "AiChatConversation_conversation"
                        }
                      ],
                      "storageKey": null
                    }
                  ],
                  "storageKey": null
                }
              ],
              "storageKey": "aiConversations(first:1)"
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
  "type": "DocumentResponse",
  "abstractKey": "__isDocumentResponse"
};
})();

(node as any).hash = "29e17047b1c95bfd731d49f4beeb980f";

export default node;
