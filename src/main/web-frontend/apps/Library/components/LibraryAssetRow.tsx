import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import {graphql, useFragment} from "react-relay";
import LibraryDeleteAssetButton from "apps/Library/components/LibraryDeleteAssetButton";
import {getFailureReasonLabel} from "apps/Library/components/getFailureReasonLabel";
import {useDeleteDocument} from "apps/Library/components/useDeleteDocument";
import {AssetStatus, LibraryAssetRow_asset$key} from "__generated__/relay/LibraryAssetRow_asset.graphql";
import {LibraryRoutes} from "__generated__/routes/LibraryRoutes";

const styles = stylex.create({
  cell: {
    paddingVertical: 10,
    paddingHorizontal: 12,
    borderBottomWidth: 1,
    borderBottomStyle: 'solid',
    borderBottomColor: '#F0F0F0',
    fontSize: 14,
  },
  name: {
    overflowWrap: 'anywhere',
  },
  failed: {
    color: '#B91C1C',
  },
  actions: {
    display: 'flex',
    alignItems: 'baseline',
    gap: 12,
  },
  editLink: {
    fontSize: 14,
    color: '#2563EB',
    textDecoration: 'none',
  },
});

type Props = {
  asset: LibraryAssetRow_asset$key,
  connectionId: string,
}

export default function LibraryAssetRow(props: Props) {
  const asset = useFragment(
    graphql`
      fragment LibraryAssetRow_asset on Document {
        id
        displayName
        status
        failureReason
        hasSearchableText
        formattedSize
        createdAt
      }
    `,
    props.asset
  )

  const {deleteDocument, isDeleting} = useDeleteDocument(props.connectionId)

  return (
    <tr>
      <td sx={[styles.cell, styles.name]}>
        <SpaLink to={LibraryRoutes.ViewAsset({assetId: asset.id})}>{asset.displayName}</SpaLink>
      </td>
      <td sx={[styles.cell, hasFailed(asset.status) && styles.failed]}>
        {getStatusLabel(asset.status, asset.hasSearchableText)}
        {asset.failureReason != null && `: ${getFailureReasonLabel(asset.failureReason)}`}
      </td>
      <td sx={styles.cell}>{asset.formattedSize ?? "—"}</td>
      <td sx={styles.cell}>{formatUploadTime(asset.createdAt)}</td>
      <td sx={styles.cell}>
        <div sx={styles.actions}>
          <SpaLink to={LibraryRoutes.EditAsset({assetId: asset.id})} {...stylex.props(styles.editLink)}>
            Edit
          </SpaLink>

          <LibraryDeleteAssetButton
            displayName={asset.displayName}
            isDeleting={isDeleting}
            onDelete={() => deleteDocument(asset.id)}
          />
        </div>
      </td>
    </tr>
  )
}

function formatUploadTime(createdAt: string): string {
  return new Date(createdAt).toLocaleString(undefined, {dateStyle: 'medium', timeStyle: 'short'})
}

function getStatusLabel(status: AssetStatus, hasSearchableText: boolean | null | undefined): string {
  switch (status) {
    case 'PENDING':
      return "Uploading"
    case 'UPLOADED':
      return "Uploaded"
    case 'FAILED':
      return "Failed"
    case 'INGESTING':
      return "Processing"
    case 'INGESTED':
      return hasSearchableText === false ? "No searchable text" : "Ready"
    case 'INGESTION_FAILED':
      return "Processing failed"
    default:
      status satisfies '%future added value'
      return status
  }
}

function hasFailed(status: AssetStatus): boolean {
  return status === 'FAILED' || status === 'INGESTION_FAILED'
}
