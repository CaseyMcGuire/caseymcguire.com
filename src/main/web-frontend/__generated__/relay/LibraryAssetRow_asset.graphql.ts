/**
 * @generated SignedSource<<05728953aa613f8a8d90de468a56fef6>>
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

(node as any).hash = "11a7a30380d058ae902143c1e47cf350";

export default node;
