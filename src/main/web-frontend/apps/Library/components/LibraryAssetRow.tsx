import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql, useFragment} from "react-relay";
import {AssetStatus, LibraryAssetRow_asset$key} from "__generated__/relay/LibraryAssetRow_asset.graphql";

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
});

type Props = {
  asset: LibraryAssetRow_asset$key,
}

export default function LibraryAssetRow(props: Props) {
  const asset = useFragment(
    graphql`
      fragment LibraryAssetRow_asset on Asset {
        displayName
        status
        formattedSize
        createdAt
      }
    `,
    props.asset
  )

  return (
    <tr>
      <td sx={[styles.cell, styles.name]}>{asset.displayName}</td>
      <td sx={[styles.cell, asset.status === 'FAILED' && styles.failed]}>
        {getStatusLabel(asset.status)}
      </td>
      <td sx={styles.cell}>{asset.formattedSize ?? "—"}</td>
      <td sx={styles.cell}>{new Date(asset.createdAt).toLocaleString()}</td>
    </tr>
  )
}

function getStatusLabel(status: AssetStatus): string {
  switch (status) {
    case 'PENDING':
      return "Uploading"
    case 'UPLOADED':
      return "Uploaded"
    case 'FAILED':
      return "Failed"
    default:
      return status
  }
}
