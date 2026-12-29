import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql, usePaginationFragment} from "react-relay";
import {LibraryAssetList_query$key} from "__generated__/relay/LibraryAssetList_query.graphql";
import {LibraryAssetListPaginationQuery} from "__generated__/relay/LibraryAssetListPaginationQuery.graphql";
import LibraryAssetRow from "apps/Library/components/LibraryAssetRow";

const PAGE_SIZE = 20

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
  loadMore: {
    marginTop: 16,
    cursor: 'pointer',
  },
});

type Props = {
  query: LibraryAssetList_query$key,
}

export default function LibraryAssetList(props: Props) {
  const {data, loadNext, hasNext, isLoadingNext} = usePaginationFragment<
    LibraryAssetListPaginationQuery,
    LibraryAssetList_query$key
  >(
    graphql`
      fragment LibraryAssetList_query on Query
      @argumentDefinitions(
        first: { type: "Int", defaultValue: 20 }
        after: { type: "String" }
      )
      @refetchable(queryName: "LibraryAssetListPaginationQuery") {
        assets(first: $first, after: $after)
        @connection(key: "LibraryAssetList_assets") {
          edges {
            node {
              id
              ...LibraryAssetRow_asset
            }
          }
        }
      }
    `,
    props.query
  )

  const edges = data.assets.edges

  if (edges.length === 0) {
    return <p sx={styles.empty}>Nothing has been uploaded yet.</p>
  }

  return (
    <div>
      <table sx={styles.table}>
        <thead>
          <tr>
            <th sx={styles.headerCell}>Name</th>
            <th sx={styles.headerCell}>Status</th>
            <th sx={styles.headerCell}>Size</th>
            <th sx={styles.headerCell}>Uploaded</th>
          </tr>
        </thead>
        <tbody>
          {edges.map(edge => (
            <LibraryAssetRow key={edge.node.id} asset={edge.node} />
          ))}
        </tbody>
      </table>
      {hasNext && (
        <button
          sx={styles.loadMore}
          disabled={isLoadingNext}
          onClick={() => loadNext(PAGE_SIZE)}
        >
          {isLoadingNext ? "Loading…" : "Load more"}
        </button>
      )}
    </div>
  )
}
