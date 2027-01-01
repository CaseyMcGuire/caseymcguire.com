import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {LibraryAssetList_query$data} from "__generated__/relay/LibraryAssetList_query.graphql";
import LibraryAssetRow from "apps/Library/components/LibraryAssetRow";

const styles = stylex.create({
  table: {
    width: '100%',
    borderCollapse: 'collapse',
  },
  headerCell: {
    textAlign: 'left',
    fontSize: 13,
    fontWeight: 'bold',
    color: '#525252',
    paddingVertical: 8,
    paddingHorizontal: 12,
    borderBottomWidth: 1,
    borderBottomStyle: 'solid',
    borderBottomColor: '#E5E5E5',
  },
  empty: {
    color: '#525252',
  },
});

type Props = {
  edges: LibraryAssetList_query$data['documents']['edges'],
  connectionId: string,
}

export default function LibraryAssetTable(props: Props) {
  if (props.edges.length === 0) {
    return <p sx={styles.empty}>Nothing has been uploaded yet.</p>
  }

  return (
    <table sx={styles.table}>
      <thead>
        <tr>
          <th sx={styles.headerCell}>Name</th>
          <th sx={styles.headerCell}>Status</th>
          <th sx={styles.headerCell}>Size</th>
          <th sx={styles.headerCell}>Uploaded</th>
          <th sx={styles.headerCell} />
        </tr>
      </thead>
      <tbody>
        {props.edges.map(edge => (
          <LibraryAssetRow key={edge.node.id} asset={edge.node} connectionId={props.connectionId} />
        ))}
      </tbody>
    </table>
  )
}
