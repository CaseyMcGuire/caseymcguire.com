import * as React from "react";
import LibraryDocumentEditPage from "apps/Library/components/LibraryDocumentEditPage";
import type {EditAssetContext} from "__generated__/routes/LibraryRoutes";

type Props = EditAssetContext;

export default function LibraryEditAssetPage(props: Props) {
  return (
    <LibraryDocumentEditPage assetId={props.params.assetId} wasOpenedFromViewer={props.queryString.from === 'viewer'} />
  )
}
