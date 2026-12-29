/**
 * @generated SignedSource<<5ec7ff65dffcc8ce91c210fceebfe5a8>>
 * @lightSyntaxTransform
 */

/* tslint:disable */
/* eslint-disable */
// @ts-nocheck

import { ReaderFragment } from 'relay-runtime';
export type AssetStatus = "FAILED" | "PENDING" | "UPLOADED" | "%future added value";
import { FragmentRefs } from "relay-runtime";
export type LibraryAssetRow_asset$data = {
  readonly createdAt: string;
  readonly displayName: string;
  readonly formattedSize: string | null | undefined;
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

(node as any).hash = "98d886166f154399c4ce11c8450c796c";

export default node;
