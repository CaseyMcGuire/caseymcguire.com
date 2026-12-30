/**
 * @generated SignedSource<<17f764c5588cf2ecc9ec5e1b1c01fe24>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
export type AssetFailureReason = "FILE_MISSING" | "NOT_A_PDF" | "TIMED_OUT" | "TOO_LARGE" | "%future added value";
export type AssetStatus = "FAILED" | "INGESTED" | "INGESTING" | "INGESTION_FAILED" | "PENDING" | "UPLOADED" | "%future added value";
import { FragmentRefs } from "relay-runtime";
export type LibraryAssetRow_asset$data = {
  readonly createdAt: string;
  readonly displayName: string;
  readonly failureReason: AssetFailureReason | null | undefined;
  readonly formattedSize: string | null | undefined;
  readonly hasSearchableText: boolean | null | undefined;
  readonly id: string;
  readonly status: AssetStatus;
  readonly " $fragmentType": "LibraryAssetRow_asset";
};
export type LibraryAssetRow_asset$key = {
  readonly " $data"?: LibraryAssetRow_asset$data;
  readonly " $fragmentSpreads": FragmentRefs<"LibraryAssetRow_asset">;
};

const node: ReaderFragment = {
  "argumentDefinitions": [],
  "kind": "Fragment",
  "metadata": null,
  "name": "LibraryAssetRow_asset",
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
  "type": "Asset",
  "abstractKey": null
};

(node as any).hash = "91cdd424c23c61d0773891016c3dce83";

export default node;
