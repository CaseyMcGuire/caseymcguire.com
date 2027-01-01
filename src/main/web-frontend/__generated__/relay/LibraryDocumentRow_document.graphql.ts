/**
 * @generated SignedSource<<6ca9978d64cf9ef0e00732f5727809aa>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
export type AssetFailureReason = "FILE_MISSING" | "NOT_A_PDF" | "TIMED_OUT" | "TOO_LARGE" | "%future added value";
export type AssetStatus = "FAILED" | "INGESTED" | "INGESTING" | "INGESTION_FAILED" | "PENDING" | "UPLOADED" | "%future added value";
import { FragmentRefs } from "relay-runtime";
export type LibraryDocumentRow_document$data = {
  readonly createdAt: string;
  readonly displayName: string;
  readonly failureReason: AssetFailureReason | null | undefined;
  readonly formattedSize: string | null | undefined;
  readonly hasSearchableText: boolean | null | undefined;
  readonly id: string;
  readonly status: AssetStatus;
  readonly " $fragmentType": "LibraryDocumentRow_document";
};
export type LibraryDocumentRow_document$key = {
  readonly " $data"?: LibraryDocumentRow_document$data;
  readonly " $fragmentSpreads": FragmentRefs<"LibraryDocumentRow_document">;
};

const node: ReaderFragment = {
  "argumentDefinitions": [],
  "kind": "Fragment",
  "metadata": null,
  "name": "LibraryDocumentRow_document",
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
  ],
  "type": "Document",
  "abstractKey": null
};

(node as any).hash = "1237ce8e167701a760b1f16d3c476eba";

export default node;
