import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {SpaLink} from "@spa-kit/react-router";
import {graphql, useFragment} from "react-relay";
import LibraryDeleteDocumentButton from "apps/Library/components/LibraryDeleteDocumentButton";
import {getFailureReasonLabel} from "apps/Library/components/getFailureReasonLabel";
import {useDeleteDocument} from "apps/Library/components/useDeleteDocument";
import {AssetStatus, LibraryDocumentRow_document$key} from "__generated__/relay/LibraryDocumentRow_document.graphql";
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
  document: LibraryDocumentRow_document$key,
  connectionId: string,
}

export default function LibraryDocumentRow(props: Props) {
  const document = useFragment(
    graphql`
      fragment LibraryDocumentRow_document on Document {
        id
        displayName
        status
        failureReason
        hasSearchableText
        formattedSize
        createdAt
      }
    `,
    props.document
  )

  const {deleteDocument, isDeleting} = useDeleteDocument(props.connectionId)

  return (
    <tr>
      <td sx={[styles.cell, styles.name]}>
        <SpaLink to={LibraryRoutes.ViewAsset({assetId: document.id})}>{document.displayName}</SpaLink>
      </td>
      <td sx={[styles.cell, hasFailed(document.status) && styles.failed]}>
        {getStatusLabel(document.status, document.hasSearchableText)}
        {document.failureReason != null && `: ${getFailureReasonLabel(document.failureReason)}`}
      </td>
      <td sx={styles.cell}>{document.formattedSize ?? "—"}</td>
      <td sx={styles.cell}>{formatUploadTime(document.createdAt)}</td>
      <td sx={styles.cell}>
        <div sx={styles.actions}>
          <SpaLink to={LibraryRoutes.EditAsset({assetId: document.id})} {...stylex.props(styles.editLink)}>
            Edit
          </SpaLink>

          <LibraryDeleteDocumentButton
            displayName={document.displayName}
            isDeleting={isDeleting}
            onDelete={() => deleteDocument(document.id)}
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
