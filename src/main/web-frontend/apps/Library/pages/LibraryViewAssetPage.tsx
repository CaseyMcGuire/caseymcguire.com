import * as React from "react";
import LibraryDocumentViewPage from "apps/Library/components/LibraryDocumentViewPage";
import type {ViewAssetContext} from "__generated__/routes/LibraryRoutes";

type Props = ViewAssetContext;

export default function LibraryViewAssetPage(props: Props) {
  return (
    <LibraryDocumentViewPage assetId={props.params.assetId} />
  )
}
