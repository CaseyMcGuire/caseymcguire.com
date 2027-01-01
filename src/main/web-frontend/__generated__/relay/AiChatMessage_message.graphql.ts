/**
 * @generated SignedSource<<c096dd56eb1563bfbdad5aec0ba3e4a3>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
export type AiMessageRole = "ASSISTANT" | "SYSTEM" | "TOOL" | "USER" | "%future added value";
import { FragmentRefs } from "relay-runtime";
export type AiChatMessage_message$data = {
  readonly content: string;
  readonly model: {
    readonly effortLabel: string | null | undefined;
    readonly label: string;
  } | null | undefined;
  readonly role: AiMessageRole;
  readonly thinkingSummary: string | null | undefined;
  readonly " $fragmentType": "AiChatMessage_message";
};
export type AiChatMessage_message$key = {
  readonly " $data"?: AiChatMessage_message$data;
  readonly " $fragmentSpreads": FragmentRefs<"AiChatMessage_message">;
};

const node: ReaderFragment = {
  "argumentDefinitions": [],
  "kind": "Fragment",
  "metadata": null,
  "name": "AiChatMessage_message",
  "selections": [
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "role",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "content",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "kind": "ScalarField",
      "name": "thinkingSummary",
      "storageKey": null
    },
    {
      "alias": null,
      "args": null,
      "concreteType": null,
      "kind": "LinkedField",
      "name": "model",
      "plural": false,
      "selections": [
        {
          "alias": null,
          "args": null,
          "kind": "ScalarField",
          "name": "label",
          "storageKey": null
        },
        {
          "alias": null,
          "args": null,
          "kind": "ScalarField",
          "name": "effortLabel",
          "storageKey": null
        }
      ],
      "storageKey": null
    }
  ],
  "type": "AiMessage",
  "abstractKey": null
};

(node as any).hash = "28f02bdb3db30b13dfb23fd7391eca90";

export default node;
