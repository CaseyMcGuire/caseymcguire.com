import * as React from "react";
import LibraryAssetViewPage from "apps/Library/components/LibraryAssetViewPage";
import type {ViewAssetContext} from "__generated__/routes/LibraryRoutes";

type Props = ViewAssetContext;

export default function LibraryViewAssetPage(props: Props) {
  return (
    <LibraryAssetViewPage assetId={props.params.assetId} />
  )
}
