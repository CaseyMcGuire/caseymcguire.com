import * as React from "react";
import * as stylex from "@stylexjs/stylex";
import {graphql, usePaginationFragment} from "react-relay";
import {LibraryAssetList_query$key} from "__generated__/relay/LibraryAssetList_query.graphql";
import {LibraryAssetListPaginationQuery} from "__generated__/relay/LibraryAssetListPaginationQuery.graphql";
import LibraryAssetTable from "apps/Library/components/LibraryAssetTable";
import LibraryUploadButton from "apps/Library/components/LibraryUploadButton";
import {useDocumentUpload} from "apps/Library/components/useDocumentUpload";

const PAGE_SIZE = 20

const styles = stylex.create({
  uploadButton: {
    marginBottom: 24,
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
        documents(first: $first, after: $after)
        @connection(key: "LibraryAssetList_documents") {
          __id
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

  const connectionId = data.documents.__id
  const {uploadFile, isUploading, errorMessage} = useDocumentUpload(connectionId)

  return (
    <div>
      <div sx={styles.uploadButton}>
        <LibraryUploadButton
          onFileChosen={uploadFile}
          isUploading={isUploading}
          errorMessage={errorMessage}
        />
      </div>
      <LibraryAssetTable edges={data.documents.edges} connectionId={connectionId} />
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
