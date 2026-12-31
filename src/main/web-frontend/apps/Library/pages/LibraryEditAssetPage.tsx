import * as React from "react";
import LibraryAssetEditPage from "apps/Library/components/LibraryAssetEditPage";
import type {EditAssetContext} from "__generated__/routes/LibraryRoutes";

type Props = EditAssetContext;

export default function LibraryEditAssetPage(props: Props) {
  return (
    <LibraryAssetEditPage assetId={props.params.assetId} wasOpenedFromViewer={props.queryString.from === 'viewer'} />
  )
}
